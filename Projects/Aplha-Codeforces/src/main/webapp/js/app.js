window.notify = function (message) {
    $.notify(message, {
        position: "right bottom",
        className: "success"
    });
}

window.notifyError = function (message) {
    $.notify(message, {
        position: "right bottom",
        className: "error"
    });
}

window.ajax = function (action, $error, ...parameters) {
    $.ajax({
        type: "POST",
        dataType: "json",
        data: Object.assign({ action }, ...parameters),

        success: function (response) {
            if (response["error"]) {
                $error.text(response["error"]);
            }
            if (response["redirect"]) {
                location.href = response["redirect"];
            }
        }
    });
}

