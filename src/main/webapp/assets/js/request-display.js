const requestDisplay = {
  id: value => "REQ-" + String(value).padStart(3, "0"),
  label: value => value[0] + value.slice(1).toLowerCase(),
  date(value) {
    if (!value) return "—";
    const m = String(value).match(/^(\d{4})-(\d\d)-(\d\d)[ T](\d\d):(\d\d)/);
    if (!m) return String(value);
    const month = "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec".split(" ")[Number(m[2])-1];
    return m[3]+" "+month+" "+m[1]+", "+String(Number(m[4])%12 || 12).padStart(2,"0")+":"+m[5]+(Number(m[4])>=12?" PM":" AM");
  },
  value(row, value) {
    if (value == null) return "Not recorded";
    return row.request_type === "ATTENDANCE" ? this.label(String(value)) : String(value);
  },
  line(td, text, kind = "detail") {
    if (!text) return;
    const span = document.createElement("span");
    span.className = "request-" + kind;
    span.textContent = text;
    td.append(span);
  },
  badge(td, status) {
    this.line(td,this.label(status),"badge request-"+status);
  }
};
