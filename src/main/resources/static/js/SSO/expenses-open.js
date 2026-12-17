// Submits the Expenses sign-in form straight away. The button stays as a fallback.
document.addEventListener('DOMContentLoaded', function () {
    var form = document.getElementById('expensesSso');
    if (form) form.submit();
});
