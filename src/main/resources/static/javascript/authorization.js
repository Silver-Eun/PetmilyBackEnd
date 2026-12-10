"use strict";

(function () {
    function showAuthorizationAlert(status) {
        if (status === 401) {
            alert("관리자 로그인이 필요합니다. 관리자 계정으로 로그인해 주세요.");
            return true;
        }
        if (status === 403) {
            alert("관리자 권한이 없습니다. 관리자 ID로 로그인해 주세요.");
            return true;
        }
        return false;
    }

    if (window.axios) {
        axios.interceptors.response.use(
            response => response,
            error => {
                if (error.response && (error.response.status === 401 || error.response.status === 403)) {
                    showAuthorizationAlert(error.response.status);
                    error.authorizationAlertShown = true;
                }
                return Promise.reject(error);
            }
        );
    }

    if (window.jQuery) {
        jQuery(document).ajaxError(function (_event, xhr) {
            showAuthorizationAlert(xhr.status);
        });
    }
})();
