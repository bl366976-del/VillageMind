import copy, hashlib, io, json, subprocess, sys, tempfile, unittest, zipfile
from pathlib import Path
from verify_delivery import verify, validate_manifest, DeliveryError

def as_zip():
    b=io.BytesIO()
    with zipfile.ZipFile(b,'w') as z:
        z.writestr('fabric.mod.json','{"id":"villagemind","version":"test"}')
    return b.getvalue()

def sha(data): return hashlib.sha256(data).hexdigest()

class VerifyTest(unittest.TestCase):
    def setUp(self):
        self.t=tempfile.TemporaryDirectory()
        self.root=Path(self.t.name)
        self.jar=as_zip()
        mid=len(self.jar)//2
        self.data={'p1.bin':self.jar[:mid],'p2.bin':self.jar[mid:],'source.zip':as_zip(),'native.mp4':b'media','report.md':b'report'}
        self.manifest={'schema':1,'repo':'bl366976-del/VillageMind','version':'example','jar':{'name':'example.jar','sha256':sha(self.jar),'size':len(self.jar),'parts':['p1.bin','p2.bin']},'files':[]}
        for name, raw in self.data.items():
            role={'source.zip':'sources','native.mp4':'native_video','report.md':'report'}.get(name,'part')
            self.manifest['files'].append({'name':name,'role':role,'sha256':sha(raw),'size':len(raw),'commit':'a'*40,'path':'deliveries/exact/'+name})
        self.out=self.root/'out'
    def tearDown(self):self.t.cleanup()
    def fetch(self, entry):return io.BytesIO(self.data[entry['name']])
    def test_reconstruct_exact_and_preserve_evidence(self):
        result=verify(self.manifest,self.out,self.fetch)
        self.assertEqual((self.out/'example.jar').read_bytes(),self.jar)
        self.assertEqual((self.out/'source.zip').read_bytes(),self.data['source.zip'])
        self.assertEqual(result['sha256'],sha(self.jar))
    def test_corrupt_same_length_no_partial_publish(self):
        self.data['p1.bin']=b'X'*len(self.data['p1.bin'])
        with self.assertRaises(DeliveryError):verify(self.manifest,self.out,self.fetch)
        self.assertFalse(self.out.exists())
    def test_missing_video_no_partial_publish(self):
        def missing(entry):
            if entry['name']=='native.mp4':raise FileNotFoundError('missing')
            return self.fetch(entry)
        with self.assertRaises(DeliveryError):verify(self.manifest,self.out,missing)
        self.assertFalse(self.out.exists())
    def test_wrong_jar_hash_rejected(self):
        self.manifest['jar']['sha256']='0'*64
        with self.assertRaises(DeliveryError):verify(self.manifest,self.out,self.fetch)
        self.assertFalse(self.out.exists())
    def test_already_exists_never_overwrite(self):
        self.out.mkdir()
        (self.out/'existing.txt').write_text('keep')
        with self.assertRaises(DeliveryError):verify(self.manifest,self.out,self.fetch)
        self.assertEqual((self.out/'existing.txt').read_text(),'keep')
    def test_missing_sources_role_rejected(self):
        self.manifest['files']=[x for x in self.manifest['files'] if x['role']!='sources']
        with self.assertRaises(DeliveryError):validate_manifest(self.manifest)
    def test_timestamp_or_branch_is_not_immutable(self):
        self.manifest['files'][0]['commit']='main'
        with self.assertRaises(DeliveryError):validate_manifest(self.manifest)
    def test_path_traversal_rejected(self):
        self.manifest['files'][0]['path']='../../outside'
        with self.assertRaises(DeliveryError):validate_manifest(self.manifest)
    def test_duplicate_part_rejected(self):
        self.manifest['jar']['parts']=['p1.bin','p1.bin']
        with self.assertRaises(DeliveryError):validate_manifest(self.manifest)
    def test_local_path_traversal_rejected(self):
        self.manifest['files'][0]['name']='../outside'
        with self.assertRaises(DeliveryError):validate_manifest(self.manifest)
    def test_invalid_source_archive_rejected(self):
        data=b'not a zip'
        self.data['source.zip']=data
        entry=next(x for x in self.manifest['files'] if x['name']=='source.zip')
        entry.update(size=len(data),sha256=sha(data))
        with self.assertRaises(DeliveryError):verify(self.manifest,self.out,self.fetch)
        self.assertFalse(self.out.exists())
    def test_oversize_stream_rejected(self):
        self.data['p1.bin']+=b'x'
        with self.assertRaises(DeliveryError):verify(self.manifest,self.out,self.fetch)
        self.assertFalse(self.out.exists())

if __name__=='__main__':unittest.main()
