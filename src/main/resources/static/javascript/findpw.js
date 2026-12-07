"use strict";

function findpwf() {
    window.location.href = "/api/user/Findpwf";
}

function findpw() {
    const data = {
        user_id: document.getElementById("id").value,
        user_email: document.getElementById("email").value
    };

    axios.post("/api/user/findpw", data)
        .then(response => alert(response.data))
        .catch(() => alert("비밀번호 재설정 요청에 실패했습니다."));
}

function newpwf() {
    window.location.href = "/api/user/newpwf";
}
