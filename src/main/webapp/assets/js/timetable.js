document.addEventListener('DOMContentLoaded', () => {
 const group = document.getElementById('scheduleEntry');
 if (!group) return;
 const button = document.getElementById('validateSchedule');
 const message = document.getElementById('scheduleMessage');
 const fields = ['scheduleClass','scheduleSubject','scheduleTeacher','scheduleDay','scheduleStart','scheduleEnd'].map(id => document.getElementById(id));
 if (!button || !message || fields.some(field => !field)) return;
 const days = ['Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday'];
 const time = /^(?:[01]\d|2[0-3]):[0-5]\d$/;
 button.addEventListener('click', () => {
   const [cls,subject,teacher,day,start,end] = fields.map(field => field.value.trim());
   if ([cls,subject,teacher].some(value => !value || value.length > 100)) { message.textContent = 'Enter class, subject and teacher (1–100 characters each).'; return; }
   if (!days.includes(day)) { message.textContent = 'Select a valid day.'; return; }
   if (!time.test(start) || !time.test(end) || start >= end) { message.textContent = 'Enter valid times; end must be after start.'; return; }
   message.textContent = 'Entry details are valid. Nothing has been saved; backend integration is pending.';
 });
 group.addEventListener('input', () => { message.textContent = ''; });
 button.disabled = false;
});
