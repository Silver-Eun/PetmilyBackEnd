package com.petmily.controller;

import com.petmily.domain.*;
import com.petmily.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import jakarta.servlet.http.HttpSession;

import java.util.List;

@RestController
@RequestMapping("/api/rscart")
@Log4j2
@RequiredArgsConstructor
public class RestCartController {

    private final CartService cservice;
    private final OrderProductService opservice;
    private final OrderDetailService odservice;
    private final ProductService pservice;

    // => React Connect Test
    @GetMapping("/cartList")
    public ResponseEntity<List<CartDTO>> cartList(HttpSession session) {
        log.info("Session loginID: " + session.getAttribute("loginID"));
        log.info("Session loginName: " + session.getAttribute("loginName"));
        String user_id = (String) session.getAttribute("loginID");

        // 세션이 비어있으면 실행하지 않고 403 Forbidden 응답 반환
        if (user_id == null || user_id.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        List<CartDTO> CartList = cservice.selectList(user_id);
        return new ResponseEntity<>(CartList, HttpStatus.OK);
    }

    // ** 리액트 장바구니 상품 삭제
    @DeleteMapping("/cdelete/{ii}/{jj}")
    public ResponseEntity<?> cdelete(HttpSession session, @PathVariable("ii") String user_id, @PathVariable("jj") int product_id,
                                     CartDTO dto) {
        if (!user_id.equals(session.getAttribute("loginID"))) return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        dto.setUser_id(user_id);
        dto.setProduct_id(product_id);
        if (cservice.delete(dto) > 0) {
            log.info("** cdelete HttpStatus.OK => " + HttpStatus.OK);
            return new ResponseEntity<>("상품 삭제 성공", HttpStatus.OK);
        } else {
            log.info("** cdelete HttpStatus.BAD_GATEWAY => " + HttpStatus.BAD_GATEWAY);
            return new ResponseEntity<>("상품 삭제 실패", HttpStatus.BAD_GATEWAY);
        }
    }

    // ** 리액트 상품상세페이지 장바구니 추가 Post
    @PostMapping(value = "/cartInsert/{ii}/{jj}")
    public ResponseEntity<?> cartInsert(HttpSession session, @PathVariable("ii") int product_id, @PathVariable("jj") int product_cnt) {
        try {
            // 세션에서 로그인 아이디를 가져오기
            String user_id = (String) session.getAttribute("loginID");

            // user_id null
            if (user_id == null) {
                return new ResponseEntity<>("로그인 해주세요.", HttpStatus.UNAUTHORIZED);
            }

            // 세션에서 가져온 로그인 아이디와 상품 ID를 사용하여 처리
            cservice.insert(user_id, product_id, product_cnt);

            return new ResponseEntity<>("장바구니 추가 완료", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in cartInsertP", e);
            return new ResponseEntity<>("장바구니 추가 실패", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ** 리액트 홈 장바구니 추가 Post
    @PostMapping(value = "/cartInsertP/{jj}")
    public ResponseEntity<?> cartInsertP(HttpSession session, @PathVariable("jj") int product_id) {
        try {
            // 세션에서 로그인 아이디를 가져오기
            String user_id = (String) session.getAttribute("loginID");

            // user_id null
            if (user_id == null) {
                return new ResponseEntity<>("로그인 해주세요.", HttpStatus.UNAUTHORIZED);
            }

            // 세션에서 가져온 로그인 아이디와 상품 ID를 사용하여 처리
            cservice.insertP(user_id, product_id);

            return new ResponseEntity<>("장바구나 추가 완료", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in cartInsertP", e);
            return new ResponseEntity<>("장바구니 추가 실패", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


    // 리액트 장바구니 수량 Up 아이콘 Post
    @PostMapping(value = "/cartCntUp/{jj}")
    public ResponseEntity<?> cartCntUp(HttpSession session, @PathVariable("jj") int product_id) {
        try {
            // 세션에서 로그인 아이디를 가져오기
            String user_id = (String) session.getAttribute("loginID");

            // user_id null
            if (user_id == null) {
                return new ResponseEntity<>("로그인 해주세요.", HttpStatus.UNAUTHORIZED);
            }

            // 세션에서 가져온 로그인 아이디와 상품 ID를 사용하여 처리
            cservice.upCnt(user_id, product_id);

            return new ResponseEntity<>("수량 증가 완료", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in cartCntUp", e);
            return new ResponseEntity<>("수량 추가 실패", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // 리액트 장바구니 수량 Down 아이콘 Post
    @PostMapping(value = "/cartCntDown/{jj}")
    public ResponseEntity<?> cartCntDown(HttpSession session, @PathVariable("jj") int product_id) {
        try {
            // 세션에서 로그인 아이디를 가져오기
            String user_id = (String) session.getAttribute("loginID");

            // user_id null
            if (user_id == null) {
                return new ResponseEntity<>("로그인 해주세요.", HttpStatus.UNAUTHORIZED);
            }

            // 세션에서 가져온 로그인 아이디와 상품 ID를 사용하여 처리
            cservice.downCnt(user_id, product_id);

            return new ResponseEntity<>("수량 감소 완료", HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in cartCntDown", e);
            return new ResponseEntity<>("수량 감소 실패", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // ===============================================================

    @PostMapping(value = "/order")
    @Transactional
    public ResponseEntity<String> order(HttpSession session, @RequestBody OrderProductDTO opdto) {

        try {
            String userId = (String) session.getAttribute("loginID");
            if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
            if (!opservice.acquireOrderCreationLock()) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("주문 처리 중입니다. 잠시 후 다시 시도해 주세요.");
            }
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    try {
                        opservice.releaseOrderCreationLock();
                    } catch (RuntimeException e) {
                        log.error("주문 처리 잠금을 해제하지 못했습니다.", e);
                    }
                }
            });
            opdto.setUser_id(userId);
            // orderItems를 JSON 배열로 파싱
            JSONParser jsonParser = new JSONParser();
            JSONArray jsonArray = (JSONArray) jsonParser.parse(opdto.getOrderItems());
            if (jsonArray.isEmpty()) return ResponseEntity.badRequest().body("주문 상품이 없습니다.");
            if (jsonArray.size() > 100) return ResponseEntity.badRequest().body("주문 상품 수가 너무 많습니다.");
            long total = 0;
            List<OrderDetailDTO> orderDetails = new java.util.ArrayList<>();

            // 주문상세 insert
            for (Object item : jsonArray) {
                JSONObject jsonObject = (JSONObject) item;

                int product_id = ((Long) jsonObject.get("product_id")).intValue();
                int product_cnt = ((Long) jsonObject.get("product_cnt")).intValue();
                if (product_cnt <= 0) return ResponseEntity.badRequest().body("수량이 올바르지 않습니다.");
                ProductDTO productQuery = new ProductDTO();
                productQuery.setProduct_id(product_id);
                ProductDTO product = pservice.selectOne(productQuery);
                if (product == null || product.getProduct_price() < 0 || product.getProduct_stock() < product_cnt) {
                    return ResponseEntity.badRequest().body("상품 재고가 부족하거나 상품이 없습니다.");
                }
                int discount = Math.max(0, Math.min(100, product.getPromotion_discount()));
                int calcprice = (int) ((long) product.getProduct_price() * (100 - discount) / 100);
                total = Math.addExact(total, Math.multiplyExact((long) calcprice, product_cnt));
                if (total > Integer.MAX_VALUE) return ResponseEntity.badRequest().body("주문 금액이 너무 큽니다.");

                OrderDetailDTO detail = new OrderDetailDTO();
                detail.setProduct_id(product_id);
                detail.setProduct_cnt(product_cnt);
                detail.setProduct_kind_price(calcprice);
                orderDetails.add(detail);
            }

            opdto.setOrder_total_price((int) total);
            for (OrderDetailDTO detail : orderDetails) odservice.insert(detail);

            // 재고/판매수량 변경
            pservice.updateP();

            // 주문 테이블에 추가
            opservice.insert(opdto);

            // 장바구니 삭제
            String user_id = (String) session.getAttribute("loginID");
            cservice.deleteP(user_id);

            return ResponseEntity.status(HttpStatus.OK).body("주문 완료");
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("주문 중 에러 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("오류 발생");
        }
    }

    @DeleteMapping(value = "/deleteOrder/{ii}")
    @Transactional
    public ResponseEntity<String> dorder(HttpSession session, @PathVariable("ii") int order_key, OrderProductDTO opdto, OrderDetailDTO oddto) {

        try {
            String userId = (String) session.getAttribute("loginID");
            if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
            opdto.setOrder_key(order_key);
            OrderProductDTO order = opservice.selectOne(opdto);
            if (order == null) return ResponseEntity.notFound().build();
            if (!userId.equals(order.getUser_id())) return ResponseEntity.status(HttpStatus.FORBIDDEN).body("접근 권한이 없습니다.");
            // 상품 재고/판매 수량 롤백
            pservice.updateD(order_key);

            opdto.setOrder_key(order_key);
            oddto.setOrder_key(order_key);

            // 주문 테이블에 추가
            odservice.delete(oddto);
            opservice.delete(opdto);

            return ResponseEntity.status(HttpStatus.OK).body("주문 취소 완료");
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("** 주문 중 에러 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("오류 발생");
        }
    }

    // ===============================================================

    @GetMapping("/orderproductList")
    public ResponseEntity<List<OrderProductDTO>> orderProductList(HttpSession session) {
        String user_id = (String) session.getAttribute("loginID");
        if (user_id == null) return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        List<OrderProductDTO> OrderProductList = odservice.selectListP(user_id);
        return new ResponseEntity<>(OrderProductList, HttpStatus.OK);
    }

    // ===============================================================

    @GetMapping(value = "/inquiry/list")
    public ResponseEntity<?> inquiryList(HttpSession session) {
        String review_writer = (String) session.getAttribute("loginName");

        ResponseEntity<?> result = null;

        List<InquiryDTO> list = cservice.getInquiryList(review_writer);

        if (list != null) {
            result = ResponseEntity.status(HttpStatus.OK).body(list);
            log.info("Inquiry List HttpStatus => " + HttpStatus.OK);
        } else {
            result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
            log.info("Inquiry List HttpStatus => " + HttpStatus.BAD_GATEWAY);
        }

        return result;
    }

    // ===============================================================

    @GetMapping(value = "/review/list")
    public ResponseEntity<?> reviewList(SearchDTO searchDTO) {
        ResponseEntity<?> result = null;

        List<ReviewDTO> list = cservice.getReviewList();
        if (list != null) {
            result = ResponseEntity.status(HttpStatus.OK).body(list);
            log.info("Review List HttpStatus => " + HttpStatus.OK);
        } else {
            result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
            log.info("Review List HttpStatus => " + HttpStatus.BAD_GATEWAY);
        }

        return result;
    }
}
