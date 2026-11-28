document.addEventListener("DOMContentLoaded", () => {
    const ids = ["correctionRequestForm", "correctionFormMessage", "validateCorrectionRequest", "correctionType", "subjectName", "requestDescription"];
    const [group, message, button, type, subject, description] = ids.map(id => document.getElementById(id));
    if (![group, message, button, type, subject, description].every(Boolean)) return;
    button.addEventListener("click", () => {
        const s = subject.value.trim(), d = description.value.trim();
        let error = "", field;
        if (!["attendance", "marks"].includes(type.value)) { error = "Please select a valid correction type."; field = type; }
        else if (!s || s.length > 100) { error = "Enter a subject name of 1–100 characters."; field = subject; }
        else if (d.length < 10 || d.length > 1000) { error = "Description must contain 10–1000 characters."; field = description; }
        message.textContent = error || "Your details are valid, but submission is not available yet. Backend integration is pending.";
        if (field) field.focus();
        message.scrollIntoView({block: "nearest"});
    });
    group.addEventListener("input", () => { message.textContent = ""; });
    button.disabled = false;
});
