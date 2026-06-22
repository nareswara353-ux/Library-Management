// Library Management System - Custom JS
document.addEventListener('DOMContentLoaded', function () {
  var alerts = document.querySelectorAll('.alert.alert-dismissible');
  alerts.forEach(function (alert) {
    setTimeout(function () {
      var bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
      if (bsAlert) bsAlert.close();
    }, 5000);
  });
});

function confirmDelete(message) {
  return window.confirm(message || 'Apakah Anda yakin ingin menghapus data ini?');
}