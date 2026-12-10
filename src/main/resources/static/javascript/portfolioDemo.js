"use strict";

window.addEventListener("DOMContentLoaded", () => {
    const demoSessionKey = "petmilyPortfolioDemoNoticeShown";
    if (sessionStorage.getItem(demoSessionKey)) return;

    sessionStorage.setItem(demoSessionKey, "true");
    alert("포트폴리오 관리자 데모입니다. 실제 관리자 기능을 둘러볼 수 있으며, 데이터 변경 사항은 다른 방문자에게도 반영될 수 있습니다.");
});
