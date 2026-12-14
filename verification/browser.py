"""Use only against the local disposable demo after smoke.py."""
import os
from playwright.sync_api import sync_playwright
base='http://127.0.0.1:8080/student-performance-dashboard/'
errors=[]
with sync_playwright() as p:
 b=p.chromium.launch(executable_path=os.environ.get('CHROME'))
 print('Chromium',b.version)
 for role in ['admin','teacher','student']:
  page=b.new_page()
  page.set_default_timeout(5000)
  page.on('pageerror',lambda e:errors.append(str(e)))
  page.on('response',lambda r:errors.append(str(r.status)+' '+r.url) if r.status>=400 else None)
  page.goto(base+'login')
  page.locator('[name=loginRole][value='+role.upper()+']').check(force=True)
  page.fill('#username','demo.'+role)
  page.fill('#password',os.environ['PASS'])
  page.check('#showPassword')
  assert page.locator('#password').get_attribute('type')=='text'
  page.uncheck('#showPassword')
  page.click('#signIn')
  page.wait_for_url(base+role+'/dashboard')
  page.wait_for_load_state('networkidle')
  links=page.locator('.sidebar a[href]').evaluate_all('(links)=>links.map(a=>a.href)')
  assert len(links)>5
  for link in links:
   page.goto(link,wait_until='networkidle')
   assert page.url.startswith(base+role+'/'),link
   if 'manage/subjects' in link:
    assert 'Database lab <b>demo</b>' in page.inner_text('#recordBody') and not page.locator('#recordBody b').count()
   if link.endswith('/teacher/attendance'):
    page.select_option('#classSubject','1')
    page.wait_for_selector('#rosterRows select')
    page.fill('#attendanceDate','2026-11-21')
    page.get_by_text('Mark all present',exact=True).click()
    with page.expect_response('**/teacher/api/attendance-sessions') as resp:page.click('#saveAttendance')
    assert resp.value.status==201,resp.value.status
   if link.endswith('/teacher/assessments'):
    page.select_option('#classSubject','1')
    page.fill('#assessmentName','Browser practical')
    page.select_option('#assessmentType','PRACTICAL')
    page.fill('#maxMarks','40')
    page.fill('#assessmentDate','2026-12-01')
    with page.expect_navigation():page.click('#saveAssessment')
    page.wait_for_selector('#assessmentRows tr:has-text("Browser practical")')
    page.select_option('[name=record]',index=1)
    page.fill('.spd-controls [name=maxMarks]','50')
    with page.expect_navigation():page.locator('.spd-controls button').first.click()
   if link.endswith('/teacher/marks'):
    page.select_option('#classSubject','1')
    page.wait_for_selector('#assessmentId option:has-text("Browser practical")',state='attached')
    page.select_option('#assessmentId',index=1)
    page.click('#loadStudents')
    page.fill('#studentMarksRows input[type=number]','45')
    page.click('#saveMarks')
    page.on('dialog',lambda d:d.accept())
    with page.expect_response('**/teacher/api/publish-assessment') as resp:page.click('#publishAssessment')
    assert resp.value.status==201
   if link.endswith('/student/correction-requests'):
    page.select_option('#enrollment','1')
    page.select_option('#correctionType','MARKS')
    page.wait_for_selector('#record option',state='attached')
    page.fill('#requestedValue','19')
    page.fill('#reason','Please check my result')
    with page.expect_response('**/student/api/correction-requests') as resp:page.locator('#correctionRequestForm button').first.click()
    assert resp.value.status==201
   if 'manage/students' in link:
    page.locator('tr',has_text='demo.student').get_by_text('Edit',exact=True).click()
    assert page.input_value('#field-dateOfBirth')=='2005-01-01'
    page.click('#cancelEdit')
   if 'manage/timetable' in link:
    page.locator('#recordBody button').first.click()
    page.fill('#field-room','Lab 4')
    page.click('#saveRecord')
    page.wait_for_selector('#recordBody tr:has-text("Lab 4")')
   if link.endswith('/teacher/timetable'):
    page.select_option('[name=record]',index=1)
    page.fill('[name=room]','Lab 5')
    with page.expect_navigation():page.locator('.spd-controls button').first.click()
    page.wait_for_selector('td:has-text("Lab 5")')
   if 'progress' in link:page.wait_for_selector('#details tbody tr')
   if link.endswith('/student/profile'):assert 'ADM-DEMO' in page.inner_text('main')
   if link.endswith('/teacher/dashboard'):assert page.locator('.stat-value').first.inner_text()=='1'
   print('PASS browser',link[len(base):])
  page.set_viewport_size({'width':390,'height':844})
  page.click('#menuToggle')
  page.locator('.sidebar-logout').click()
  page.wait_for_url(base+'login')
  print('PASS mobile logout',role)
  page.close()
 b.close()
assert not errors,errors
