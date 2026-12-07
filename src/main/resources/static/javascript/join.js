"use strict"

function Joinf() {
	let url = "user/Joinf";
	axios.get(url
	).then(response => {
		document.getElementById('resultArea1').innerHTML = response.data;
	}).catch(err => {
		alert("회원가입 화면을 불러오지 못했습니다.");
	});

	document.getElementById('resultArea1').innerHTML = "";
}


function Join() {
    event.preventDefault();

    let formData = new FormData(document.getElementById('joinform'));

    let firstPart = document.getElementsByName("user_phone1")[0].value;
    let secondPart = document.getElementsByName("user_phone2")[0].value;
    let thirdPart = document.getElementsByName("user_phone3")[0].value;

    let formattedPhoneNumber = `${firstPart}-${secondPart}-${thirdPart}`;

    formData.append('user_phone', formattedPhoneNumber);


    let url = "/api/user/join";
    axios.post(url, formData, {
        headers: { "Content-Type": "multipart/form-data" }
    }).then(response => {
        alert(`처리 결과 : ${response.data}`);
        userForm();
    }).catch(err => {
        if (err.response.status === 502) alert("입력 오류");
        else alert("시스템 오류가 발생했습니다.");
    });

    document.getElementById('newPage').innerHTML = "";
}