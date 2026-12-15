"""Local disposable demonstration database ONLY. This test writes academic records."""
import os,urllib.request as u,urllib.parse as url,urllib.error as err,http.cookiejar,re,json,concurrent.futures
BASE='http://127.0.0.1:8080/spd-review/'
password=os.environ['PASS']
def client():
 return u.build_opener(u.ProxyHandler({}),u.HTTPCookieProcessor(http.cookiejar.CookieJar()))
def call(c,path,data=None,expect=200):
 if data is not None:
  data.setdefault('csrfToken',c.csrf)
  data=url.urlencode(data).encode()
 try:r=c.open(BASE+path,data,timeout=15)
 except err.HTTPError as e:r=e
 raw=r.read().decode()
 if r.status not in ([expect] if isinstance(expect,int) else expect):raise AssertionError((path,r.status,raw[:170]))
 print('PASS',path,r.status)
 return json.loads(raw) if 'application/json' in r.headers.get('Content-Type','') else raw
def login(role,user=None,pw=password,success=True):
 c=client()
 c.csrf=re.search(r'name="csrfToken"\s+value="([^"]+)"',call(c,'login'))[1]
 page=call(c,'login',dict(username=user or 'demo.'+role,password=pw,loginRole=role.upper()))
 assert ('id="signIn"' not in page)==success,(role,page[:120])
 return c
call(client(),'admin/api/classes',expect=401)
login('admin',pw='invalid',success=False)
login('teacher','demo.student',success=False)
a,t,s=map(login,['admin','teacher','student'])
for c,role in [(a,'admin'),(t,'teacher'),(s,'student')]:
 for suffix in ['dashboard','progress','settings','api/progress','api/progress?view=attendance']:
  assert call(c,role+'/'+suffix)
call(s,'admin/api/classes',expect=403)
call(a,'admin/api/students',dict(username='bad',password=password,fullName='test',admissionNumber='ABC',email='bad'),400)
call(a,'admin/update/terms',dict(id=1,startDate='2026-11-01',endDate='2027-01-31',academicYear='2026-27',termName='Semester 1',status='ACTIVE'),409)

call(t,'teacher/api/timetable',{'csrfToken':'wrong'},403)
for key in 'students teachers classes subjects terms enrollments class-subjects teacher-assignments timetable'.split():
 assert call(a,'admin/api/'+key)
for path in ['profile','terms','enrollments','reports/attendance?termId=1','reports/attendance/history?termId=1','reports/attendance/subjects?termId=1','reports/marks?termId=1','timetable?termId=1']:
 assert call(s,'student/api/'+path)
call(s,'student/api/reports/marks?termId=999',expect=404)
slot=dict(teacherAssignmentId=1,dayOfWeek='MONDAY',startTime='09:00',endTime='10:00',room='A',effectiveFrom='2026-07-01')
assert call(a,'admin/update/timetable',dict(slot,id=1))=={'updated':True}
call(t,'teacher/update/timetable',dict(slot,id=1))
call(a,'admin/api/timetable',slot.copy(),409)
call(a,'admin/update/timetable',dict(slot,id=1,startTime='10:10'),400)
call(a,'admin/update/timetable',dict(slot,id=1,effectiveTo='2026-06-01'),400)
call(a,'admin/update/timetable',dict(slot,id=1,teacherAssignmentId=999),404)
call(t,'teacher/api/timetable',dict(slot,startTime='10:00',endTime='11:00'),201)
with concurrent.futures.ThreadPoolExecutor(2) as pool:
 assert sum(x.get('created',False) for x in pool.map(lambda _:call(a,'admin/api/timetable',dict(slot,dayOfWeek='FRIDAY'),[201,409]),range(2)))==1
att=dict(classSubjectId=1,date='2026-10-10',sessionNumber=1,attendance='1:LATE')
call(t,'teacher/api/attendance-sessions',att.copy(),201)
call(t,'teacher/api/attendance-sessions',att.copy(),409)
call(t,'teacher/api/attendance-sessions',dict(att,date='2026-02-30'),400)
call(t,'teacher/api/attendance-sessions',dict(att,classSubjectId=999),403)
call(t,'teacher/update/attendance',dict(id=2,attendanceStatus='EXCUSED'))
assert len(call(t,'teacher/api/attendance-history?classSubjectId=1'))==2
exam=dict(classSubjectId=1,name='First test',type='INTERNAL',maxMarks=30,assessmentDate='2026-10-11')
eid=call(t,'teacher/api/assessments',exam.copy(),201)['id']
mark=dict(assessmentId=eid,enrollmentId=1,marks=24,remarks='Good')
for m in [-1,31]:call(t,'teacher/api/marks',dict(mark,marks=m),400)
call(t,'teacher/api/marks',dict(mark,marks=0),201)
call(t,'teacher/api/marks',mark.copy(),201)
assert call(t,'teacher/api/gradebook?assessmentId='+str(eid))[0]['remarks']=='Good'
call(t,'teacher/update/assessments',dict(exam,id=eid,maxMarks=23),400)
call(t,'teacher/update/assessments',dict(exam,id=eid,maxMarks=32))
assert len(call(s,'student/api/reports/marks?termId=1'))==1
call(t,'teacher/api/publish-assessment',dict(assessmentId=eid),201)
call(t,'teacher/update/assessments',dict(exam,id=eid),409)
assert len(call(s,'student/api/reports/marks?termId=1'))==2
req=dict(enrollmentId=1,type='MARKS',relatedRecordId=1,requestedValue=22,reason='Recount')
call(s,'student/api/correction-requests',dict(req,enrollmentId=99),403)
call(s,'student/api/correction-requests',dict(req,requestedValue=26),400)
for typ,val,decision in [('MARKS',22,'APPROVE'),('ATTENDANCE','ABSENT','APPROVE'),('PROFILE','Change name','REJECT')]:
 d=dict(req,type=typ,requestedValue=val)
 if typ=='PROFILE':del d['relatedRecordId']
 key=call(s,'student/api/correction-requests',d,201)['id']
 call(s,'student/api/correction-requests',d.copy(),409)
 review=dict(requestId=key,decision=decision,comment='Verified')
 assert call(a,'admin/api/correction-review')
 if typ=='PROFILE':
  call(t,'teacher/api/correction-review',review.copy(),403)
  call(a,'admin/api/correction-review',review.copy())
  call(a,'admin/api/correction-review',review.copy(),409)
 else:
  assert call(t,'teacher/api/correction-review')
  call(t,'teacher/api/correction-review',review.copy())
  call(t,'teacher/api/correction-review',review.copy(),409)
for r in call(a,"admin/api/correction-review"):
 if r["request_type"] != "PROFILE":
  print("Snapshot", r["previous_value"],r["requested_value"])
  assert r["previous_value"] is not None and str(r["previous_value"]) != str(r["requested_value"])
assert any(row['marks']==22 for row in call(s,'student/api/progress'))
assert any(row['attendance']=='ABSENT' for row in call(s,'student/api/progress?view=attendance'))
for key,d in [('students',dict(username='extra.student',admissionNumber='ADM-02',fullName='Another learner',password=password)),('teachers',dict(username='extra.teacher',employeeNumber='EMP-02',fullName='Another teacher',password=password)),('classes',dict(classCode='C2',className='Second class',programName='MCA',yearLevel=2)),('subjects',dict(subjectCode='DB2',subjectName='Database lab <b>demo</b>',credits=2)),('terms',dict(termName='Term 2',academicYear='2027',startDate='2027-02-01',endDate='2027-07-01',status='UPCOMING')),('enrollments',dict(studentId=2,classId=2,academicTermId=2,enrollmentDate='2027-02-02',rollNumber='2')),('class-subjects',dict(classId=2,subjectId=2,academicTermId=2)),('teacher-assignments',dict(teacherId=2,classSubjectId=2))]:
 call(a,'admin/api/'+key,d.copy(),201)
 row=call(a,'admin/api/'+key)
 call(a,'admin/update/'+key,dict(d,id=2,**({'status':'ACTIVE'} if key=='enrollments' else {})))
 call(a,'admin/api/'+key,d.copy(),409)
 if key in ('students','teachers'):call(a,'admin/api/'+key,dict(d,username='unused'),409)
call(a,'admin/api/timetable',dict(slot,teacherAssignmentId=2),409)
call(a,'admin/api/timetable',dict(slot,teacherAssignmentId=2,room='B',effectiveFrom='2027-02-01'),201)
call(a,'admin/update/teacher-assignments',dict(id=1,teacherId=2,classSubjectId=1),409)
call(a,'admin/update/class-subjects',dict(id=1,classId=1,subjectId=2,academicTermId=1),409)
other=login('teacher','extra.teacher')
call(other,'teacher/update/timetable',dict(slot,id=1,teacherAssignmentId=2),403)
assert not call(other,'teacher/api/progress')
call(a,'admin/update/account',dict(id=4,accountStatus='INACTIVE'))
login('student','extra.student',success=False)
call(a,'admin/update/account',dict(id=4,accountStatus='ACTIVE'))
call(other,'teacher/update/password',dict(currentPassword='bad',newPassword=password+'1'),403)
call(other,'teacher/update/password',dict(currentPassword=password,newPassword=password+'1'))
login('teacher','extra.teacher',password+'1')
for c in [a,t,s]:call(c,'logout',{})
call(a,'admin/api/classes',expect=401)
