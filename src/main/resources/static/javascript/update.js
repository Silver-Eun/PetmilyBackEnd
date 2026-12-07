"use strict"

function Userupdate(id) {
    let url = "user/Updatef/" + id;

    axios.get(url)
        .then(response => {
            document.getElementById('resultArea1').innerHTML = response.data;
        })
        .catch(err => {
            alert("회원 정보를 불러오지 못했습니다.");
        });

    document.getElementById('resultArea1').innerHTML = "";
}
