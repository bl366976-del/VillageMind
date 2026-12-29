import hashlib, io, json, tempfile, unittest, zipfile
from pathlib import Path
import bootstrap_core as b

class BootTests(unittest.TestCase):
    def setUp(self):
        self.tmp=tempfile.TemporaryDirectory(); self.root=Path(self.tmp.name)
    def tearDown(self):self.tmp.cleanup()
    def test_archive_extracts_without_aliases(self):
        p=self.root/'input.zip'
        with zipfile.ZipFile(p,'w') as z:z.writestr('a/b.java','class B {}')
        b.extract_zip(p,self.root/'source')
        self.assertEqual((self.root/'source/a/b.java').read_text(),'class B {}')
    def test_archive_cannot_escape(self):
        p=self.root/'bad.zip'
        with zipfile.ZipFile(p,'w') as z:z.writestr('../bad.txt','bad')
        with self.assertRaises(ValueError):b.extract_zip(p,self.root/'source')
        self.assertFalse((self.root/'bad.txt').exists())
    def test_lock_rejects_wrong_checksum(self):
        p=self.root/'part';p.write_bytes(b'foo')
        self.assertFalse(b.file_ok(p,{'size':3,'sha256':'0'*64}))
        self.assertTrue(b.file_ok(p,{'size':3,'sha256':hashlib.sha256(b'foo').hexdigest()}))
    def test_malformed_lock_path_rejected(self):
        with self.assertRaises(ValueError):b.safe_rel('../../secret')
    def test_malformed_lock_url_rejected(self):
        with self.assertRaises(ValueError):b.allowed_url('https://example.org/jdk.tar.gz')
    def test_existing_installation_never_overwritten(self):
        self.assertFalse(b.fresh_destination(self.root/'existing').exists())
        p=self.root/'existing';p.mkdir();(p/'keep').write_text('keep')
        with self.assertRaises(FileExistsError):b.fresh_destination(p)
        self.assertEqual((p/'keep').read_text(),'keep')
if __name__=='__main__':unittest.main()
