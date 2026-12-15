"""Use only against the local disposable demo after smoke.py."""
import os
from playwright.sync_api import sync_playwright
base='http://127.0.0.1:8080/spd-review/'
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
  page.set_viewport_size({'width':1500,'height':850})
  page.goto(base+role+('/correction-requests' if role=='student' else '/correction-review'),wait_until='networkidle')
  print(role,page.inner_text('table')[:550])
  assert 'Not recorded' in page.inner_text('table')
  if role=='admin':
   page.select_option('[aria-label="Request status"]','PENDING')
   assert page.inner_text('#reviewStatus')=='1 request'
   page.on('dialog',lambda dialog:dialog.accept())
   page.get_by_role('button',name='Approve',exact=True).click()
   page.wait_for_selector('#reviewStatus:has-text("0 requests")')
   page.select_option('[aria-label="Request status"]','')
   page.reload(wait_until='networkidle')
  row=page.locator('tbody tr',has_text='REQ-002').first
  print(row.inner_text())
  assert all(x in row.inner_text() for x in ['Present','Absent','Approved'])
  page.screenshot(path='corrections-'+role+'.png')
  page.set_viewport_size({'width':390,'height':844})
  assert page.evaluate('document.body.scrollWidth <= innerWidth+1')
  print('PASS',role)
  page.close()
 b.close()
assert not errors,errors
