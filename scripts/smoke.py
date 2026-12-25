import json, time, uuid, urllib.request, urllib.error
from datetime import datetime, timezone
BASE='http://localhost:8080'
def api(path, body=None):
    request=urllib.request.Request(BASE+path, data=json.dumps(body).encode() if body is not None else None, headers={'Content-Type':'application/json'})
    with urllib.request.urlopen(request,timeout=5) as response: return json.load(response)
def wait(path, predicate, timeout=30):
    start=time.monotonic()
    while time.monotonic()-start<timeout:
        try:
            result=api(path)
            if predicate(result): return result
        except (OSError, ValueError): pass
        time.sleep(.1)
    raise AssertionError('Timed out: '+path)
if __name__=='__main__':
    wait('/api/patients',lambda x:isinstance(x,list),120)
    p=api('/api/patients',{'name':'Synthetic smoke test','deviceId':str(uuid.uuid4())})['id']
    def event(flag):
        return dict(eventId=str(uuid.uuid4()),patientId=p,recordedAt=datetime.now(timezone.utc).isoformat(),heartRate=150 if flag else 80,oxygenSaturation=85 if flag else 98,temperatureC=36.5,systolic=120,diastolic=80)
    normal,flag=event(False),event(True)
    api('/api/telemetry',normal)
    start=time.monotonic()
    api('/api/telemetry',flag)
    wait('/api/alerts/'+p,lambda x:any(i['eventId']==flag['eventId'] for i in x))
    latency=time.monotonic()-start
    api('/api/telemetry',flag)
    wait('/api/history/patients/'+p,lambda x:len(x)==2)
    wait('/api/notifications/'+p,lambda x:len(x)==1)
    assert len(api('/api/alerts/'+p))==1
    try: api('/api/alerts/events',flag)
    except urllib.error.HTTPError as exc: assert exc.code==403
    else: raise AssertionError('Internal endpoint exposed')
    print('Functional checks passed; observed single alert latency: %.3fs (%s 1s target)'%(latency,'met' if latency<1 else 'missed'))
