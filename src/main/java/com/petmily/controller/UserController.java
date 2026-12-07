package com.petmily.controller;

import com.petmily.domain.UserDTO;
import com.petmily.service.UserService;
import com.petmily.service.EmailService;
import com.petmily.service.PasswordResetRateLimiter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

@Controller
@RequestMapping("api/user")
@Log4j2
@AllArgsConstructor
public class UserController {

    UserService service;
    PasswordEncoder passwordEncoder;
    EmailService emailService;
    PasswordResetRateLimiter passwordResetRateLimiter;

    @GetMapping(value = "/Loginf")
    public String Loginf(Model model) {
        model.addAttribute("banana", service.selectList());
        log.info("Loginf성공");
        return "user/Loginf";
    }

    @PostMapping(value = "/logout")
    public String logout(HttpSession session, Model model, RedirectAttributes rttr) {

        session.invalidate();
        rttr.addFlashAttribute("message", "로그아웃 성공");
        return "redirect:/api/home";
    } //logout

    @GetMapping(value = "/newpwf")
    public String newpwf(HttpSession session) {
        if (session.getAttribute("loginID") == null) return "redirect:/api/user/Loginf";
        return "user/newpwf";
    }

    @PostMapping(value = "/changePassword")
    public String changePassword(HttpServletRequest request,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("loginID") instanceof String userId)) {
            return "redirect:/api/user/Loginf";
        }
        if (newPassword.isBlank() || newPassword.getBytes(StandardCharsets.UTF_8).length > 72
                || !newPassword.equals(confirmPassword)) {
            redirectAttributes.addAttribute("error", "invalid");
            return "redirect:/api/user/newpwf";
        }

        UserDTO user = service.selectOne(UserDTO.builder().user_id(userId).build());
        if (user == null || !passwordEncoder.matches(currentPassword, user.getUser_password())) {
            redirectAttributes.addAttribute("error", "current");
            return "redirect:/api/user/newpwf";
        }

        user.setUser_password(passwordEncoder.encode(newPassword));
        if (service.pwupdate(user) < 1) {
            redirectAttributes.addAttribute("error", "failed");
            return "redirect:/api/user/newpwf";
        }

        request.changeSessionId();
        redirectAttributes.addAttribute("changed", "true");
        return "redirect:/api/user/newpwf";
    }

    @PostMapping(value = "/Login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(HttpServletRequest request, @RequestBody UserDTO dto) {
        try {
            // 입력된 비밀번호
            String inputPassword = dto.getUser_password();

            // DB에서 유저 정보 가져오기
            UserDTO storedUser = service.selectOne(dto);

            if (storedUser != null && passwordEncoder.matches(inputPassword, storedUser.getUser_password())) {
                HttpSession session = request.getSession();
                request.changeSessionId();
                // 세션에 로그인 정보 저장
                session.setAttribute("loginID", storedUser.getUser_id());
                session.setAttribute("loginName", storedUser.getUser_name());

                // 성공 응답 생성
                UserDTO responseDto = UserDTO.builder()
                        .user_id(storedUser.getUser_id())
                        .user_name(storedUser.getUser_name())
                        .build();

                return ResponseEntity.status(HttpStatus.OK).body(responseDto);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("아이디 또는 비밀번호가 잘못되었습니다.");
            }
        } catch (Exception e) {
            log.error("** 로그인 중 오류 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("시스템 오류 발생");
        }
    }


    @GetMapping(value = "/Joinf")
    public String Joinf() {
        return "user/Joinf";
    }

    @PostMapping(value = "/join")
    public ResponseEntity<String> join(UserDTO dto) {
        String rawPassword = dto.getUser_password();
        if (rawPassword == null || rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("비밀번호는 최대 72바이트까지 입력할 수 있습니다.");
        }
        try {
            // 비밀번호 암호화
            String encodedPassword = passwordEncoder.encode(dto.getUser_password());
            dto.setUser_password(encodedPassword);

            if (service.insert(dto) > 0) {
                return ResponseEntity.status(HttpStatus.OK).body("회원가입 성공");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("회원가입 실패 다시 시도하세요");
            }
        } catch (Exception e) {
            log.error("** 회원가입 중 에러 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("시스템 오류 발생");
        }
    }


    @GetMapping(value = "/Findidf")
    public String Findidf() {

        return "user/Findidf";
    }

    @PostMapping("/findid")
    public ResponseEntity<UserDTO> findUserId(HttpSession session, @RequestBody UserDTO dto) {
        ResponseEntity<UserDTO> result = null;

        String username = dto.getUser_name();
        String useremail = dto.getUser_email();
        String foundUserID = service.foundUserId(username, useremail); // 해당 메서드로 사용자 아이디 찾기

        UserDTO userDTO = new UserDTO();
        if (foundUserID != null) {
            userDTO.setUser_id(foundUserID);
            return ResponseEntity.ok(userDTO);
        } else {
            // 해당 사용자를 찾을 수 없을 때 처리
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping(value = "/Findpwf")
    public String Findpwf() {

        return "user/Findpwf";
    }

    @PostMapping("/findpw")
    @Transactional
    public ResponseEntity<?> findUserPw(HttpServletRequest request, @RequestBody UserDTO dto) {
        final String genericResponse = "입력하신 정보가 확인되면 등록된 이메일로 비밀번호 재설정 안내를 보내드립니다.";
        try {
            String userId = dto.getUser_id();
            String userEmail = dto.getUser_email();
            if (!passwordResetRateLimiter.allow(userId, request.getRemoteAddr())) return ResponseEntity.ok(genericResponse);
            if (service.foundUserPw(userId, userEmail) != null) {
                String alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
                SecureRandom random = new SecureRandom();
                StringBuilder temporaryPassword = new StringBuilder(16);
                for (int i = 0; i < 16; i++) temporaryPassword.append(alphabet.charAt(random.nextInt(alphabet.length())));
                if (service.randompw(userId, passwordEncoder.encode(temporaryPassword.toString()))) {
                    emailService.sendTemporaryPasswordEmail(userEmail, temporaryPassword.toString());
                }
            }
        } catch (RuntimeException e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("비밀번호 재설정 요청 처리 중 오류가 발생했습니다.", e);
        }
        return ResponseEntity.ok(genericResponse);
    }

    @GetMapping("/UserList")
    public String userList(Model model) {
        var users = service.selectList();
        users.forEach(user -> user.setUser_password(null));
        model.addAttribute("banana", users);

        return "user/UserList";
    }

    @GetMapping("/Updatef/{ii}")
    public String Updatef(@PathVariable("ii") String id, UserDTO dto, Model model) {
        dto.setUser_id(id);
        UserDTO user = service.selectOne(dto);
        if (user != null) user.setUser_password(null);
        model.addAttribute("banana", user);
        return "user/Updatef";
    }

    @PostMapping(value = "/Userupdate")
    public void UserUpdate(HttpServletRequest request, UserDTO dto,
                           HttpServletResponse response) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        PrintWriter out = response.getWriter();

        if (service.update(dto) > 0) {
            log.info("** update 성공 **");
            out.println("<script>");
            out.println("alert('회원정보 수정 성공');");
            // home 페이지로 이동
            out.println("location.href='/api/home';");
            out.println("</script>");
        } else {
            log.info("** update 실패 **");
            out.println("<script>");
            out.println("alert('회원정보 수정 실패');");
            // home 페이지로 이동
            out.println("location.href='/api/home';");
            out.println("</script>");
        }
        out.close();
    }


    @DeleteMapping("/UserDelete/{ii}")
    public ResponseEntity<?> pmpDelete(@PathVariable("ii") String id, UserDTO dto) {
        dto.setUser_id(id);
        if (service.delete(dto) > 0) {
            log.info("** delete HttpStatus.OK => " + HttpStatus.OK);
            return new ResponseEntity<String>("** 삭제 성공 **", HttpStatus.OK);
        } else {
            log.info("** delete HttpStatus.BAD_GATEWAY => " + HttpStatus.BAD_GATEWAY);
            return new ResponseEntity<String>("** 삭제 실패, 대상 정보를 찾을 수 없습니다 **", HttpStatus.BAD_GATEWAY);
        }
    }
}
