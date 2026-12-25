"""Export a bounded synthetic patient history period to S3; run with AWS CLI credentials."""
import argparse,json,subprocess,tempfile,urllib.request,urllib.parse,uuid,datetime
p=argparse.ArgumentParser();p.add_argument('--patient',required=True,type=uuid.UUID);p.add_argument('--from',dest='start',required=True);p.add_argument('--until',required=True);p.add_argument('--bucket',required=True);a=p.parse_args()
data=[]
for offset in range(0,10001,200):
    query=urllib.parse.urlencode({'from':a.start,'until':a.until,'limit':200,'offset':offset})
    with urllib.request.urlopen(f'http://localhost:8080/api/history/patients/{a.patient}?{query}',timeout=10) as r: page=json.load(r)
    data.extend(page)
    if len(page)<200: break
else: raise SystemExit('Export limit exceeded; use a smaller closed period')
with tempfile.NamedTemporaryFile(mode='w',suffix='.json') as f:
    json.dump(data,f);f.flush()
    key=f'history/{a.patient}/{uuid.uuid4()}.json'
    subprocess.run(['aws','s3','cp',f.name,f's3://{a.bucket}/{key}','--sse','AES256'],check=True)
print(f'Archived {len(data)} events; hot records retained')
