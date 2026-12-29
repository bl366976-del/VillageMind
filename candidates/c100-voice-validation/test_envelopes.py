import array, tempfile, unittest, zipfile, pathlib, math
from prepare_voice_envelopes import curve,process,WINDOW
class Tests(unittest.TestCase):
 def test_silence(self):self.assertEqual(curve(array.array('h',[0]*(WINDOW*3))),[0,0,0])
 def test_short(self):self.assertEqual(len(curve(array.array('h',[2000]*33))),1)
 def test_bounds(self):
  a=array.array('h',[32767]*WINDOW+[-32768]*WINDOW+[0]*WINDOW)
  v=curve(a);self.assertTrue(all(math.isfinite(x) and 0<=x<=1 for x in v));self.assertEqual(v[-1],0)
 def test_empty(self):
  with self.assertRaises(ValueError):curve(array.array('h'))
 def test_traversal(self):
  with tempfile.TemporaryDirectory() as d:
   p=pathlib.Path(d)/'test.zip'
   with zipfile.ZipFile(p,'w') as z:z.writestr('../x.ogg',b'123')
   with self.assertRaises(ValueError):process(p)
 def test_no_audio(self):
  with tempfile.TemporaryDirectory() as d:
   p=pathlib.Path(d)/'test.zip'
   with zipfile.ZipFile(p,'w') as z:z.writestr('README.md','hello')
   with self.assertRaises(ValueError):process(p)
if __name__=='__main__':unittest.main()
