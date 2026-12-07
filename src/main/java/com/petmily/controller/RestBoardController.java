package com.petmily.controller;

import com.petmily.domain.*;
import com.petmily.service.BoardService;
import com.petmily.service.EmailService;
import com.petmily.service.ProductService;
import com.petmily.service.UploadStorage;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Log4j2
public class RestBoardController {
	private final BoardService boardService;
	private final ProductService pservice;
	private final EmailService emailService;

	public RestBoardController(BoardService boardService, ProductService pservice, EmailService emailService) {
		this.boardService = boardService;
		this.pservice = pservice;
		this.emailService = emailService;
	}

	@GetMapping(value = "/notice/list")
	public ResponseEntity<?> noticeList(SearchDTO searchDTO) {
		ResponseEntity<?> result = null;

		List<NoticeDTO> list = boardService.getNoticeList(searchDTO);

		if (list != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(list);
			log.info("Notice List HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Notice List HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/noticeDetail/{id}")
	public ResponseEntity<?> noticeDetail(@PathVariable("id") int id, NoticeDTO dto) {
		dto.setNotice_id(id);
		ResponseEntity<?> result = null;

		boardService.updateNoticeCount(dto);
		NoticeDTO notice = boardService.getNotice(dto);

		if (notice != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(notice);
			log.info("Notice Detail HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Notice Detail HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/faq/list")
	public ResponseEntity<?> faqList(SearchDTO searchDTO) {
		ResponseEntity<?> result = null;

		List<FaqDTO> list = boardService.getFaqList(searchDTO);

		if (list != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(list);
			log.info("Faq List HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Faq List HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/faqDetail/{id}")
	public ResponseEntity<?> faqDetail(@PathVariable("id") int id, FaqDTO dto) {
		dto.setFaq_id(id);
		ResponseEntity<?> result = null;

		boardService.updateFaqCount(dto);
		FaqDTO faq = boardService.getFaq(dto);

		if (faq != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(faq);
			log.info("Notice Detail HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Notice Detail HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/inquiry/list")
	public ResponseEntity<?> inquiryList(SearchDTO searchDTO) {
		ResponseEntity<?> result = null;

		List<InquiryDTO> list = boardService.getInquiryList(searchDTO);

		if (list != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(list);
			log.info("Inquiry List HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Inquiry List HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/inquiryDetail/{id}")
	public ResponseEntity<?> inquiryDetail(@PathVariable("id") int id, InquiryDTO dto) {
		dto.setInquiry_id(id);
		ResponseEntity<?> result = null;

		boardService.updateInquiryCount(dto);
		InquiryDTO inquiry = boardService.getInquiry(dto);

		if (inquiry != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(inquiry);
			log.info("Inquiry Detail HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Inquiry Detail HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@PostMapping(value = "/inquiry/insert", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> inquiryInsert(HttpSession session, @RequestBody InquiryDTO dto) {
		String userId = (String) session.getAttribute("loginID");
		if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		dto.setInquiry_writer((String) session.getAttribute("loginName"));
		ResponseEntity<?> result = null;

		if (boardService.insertInquiry(dto) > 0) {
			result = ResponseEntity.status(HttpStatus.OK).body("상품문의 글작성");
			log.info("Insert new Inquiry HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("상품문의 글작성 실패");
			log.info("Insert new Inquiry HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/review/list")
	public ResponseEntity<?> reviewList(SearchDTO searchDTO) {
		ResponseEntity<?> result = null;

		List<ReviewDTO> list = boardService.getReviewList(searchDTO);
		if (list != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(list);
			log.info("Review List HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Review List HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/reviewDetail/{id}")
	public ResponseEntity<?> reviewDetail(@PathVariable("id") int id, ReviewDTO dto) {
		dto.setReview_id(id);
		ResponseEntity<?> result = null;

		boardService.updateReviewCount(dto);
		ReviewDTO review = boardService.getReview(dto);

		if (review != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(review);
			log.info("Review Detail HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Review Detail HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@PostMapping(value = "/review/insert", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
	@Transactional
	public ResponseEntity<?> reviewInsert(HttpSession session, ReviewDTO dto) throws IllegalStateException, IOException {
		String userId = (String) session.getAttribute("loginID");
		if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		if (dto.getReview_point() < 1 || dto.getReview_point() > 5
				|| boardService.userOwnsOrderDetail(userId, dto.getOrder_key(), dto.getProduct_id()) < 1) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("구매한 상품에만 리뷰를 작성할 수 있습니다.");
		}
		ReviewDTO existingReview = new ReviewDTO();
		existingReview.setOrder_key(dto.getOrder_key());
		existingReview.setProduct_id(dto.getProduct_id());
		if (boardService.getReviewTest(existingReview) != null) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body("이미 해당 주문 상품의 리뷰가 있습니다.");
		}
		dto.setUser_id(userId);
		dto.setReview_writer((String) session.getAttribute("loginName"));

		ResponseEntity<?> result = null;

		String realPath = UploadStorage.directory().toString() + File.separator;

		String file1, file2 = "";
		String file3, file4 = "";

		MultipartFile[] uploadfile1 = dto.getUploadfile1();
		if (uploadfile1 != null && uploadfile1.length > 0) {
			// 첫 번째 파일 처리
			file1 = realPath + UploadStorage.safeFilename(uploadfile1[0]);
			file2 = UploadStorage.safeFilename(uploadfile1[0]);

			// 중복 파일명 처리
			File file = new File(file1);
			while (file.exists()) {
				String extension = "";
				int dotIndex = file2.lastIndexOf('.');
				if (dotIndex != -1) {
					extension = file2.substring(dotIndex);
					file2 = file2.substring(0, dotIndex);
				}

				// 괄호 안의 숫자만 추출하여 증가시키기
				int start = file2.lastIndexOf('(');
				int end = file2.lastIndexOf(')');
				if (start != -1 && end != -1 && start < end) {
					String numberStr = file2.substring(start + 1, end);
					try {
						int fileIndex = Integer.parseInt(numberStr) + 1;
						String incrementedNumber = String.valueOf(fileIndex);
						file2 = file2.substring(0, start + 1) + incrementedNumber + ")" + extension;
					} catch (NumberFormatException e) {
						// 숫자 변환이 실패할 경우 새로운 괄호를 추가
						file2 = file2 + "(1)" + extension;
					}
				} else {
					file2 = file2 + "(1)" + extension;
				}

				file1 = realPath + file2;
				file = new File(file1);
			}

			uploadfile1[0].transferTo(new File(file1));

			// 두 번째 파일 처리
			if (uploadfile1.length > 1) {
				file3 = realPath + UploadStorage.safeFilename(uploadfile1[1]);
				file4 = UploadStorage.safeFilename(uploadfile1[1]);

				// 중복 파일명 처리 (두 번째 파일)
				File file2nd = new File(file3);
				while (file2nd.exists()) {
					String extension = "";
					int dotIndex = file4.lastIndexOf('.');
					if (dotIndex != -1) {
						extension = file4.substring(dotIndex);
						file4 = file4.substring(0, dotIndex);
					}

					// 괄호 안의 숫자만 추출하여 증가시키기
					int start = file4.lastIndexOf('(');
					int end = file4.lastIndexOf(')');
					if (start != -1 && end != -1 && start < end) {
						String numberStr = file4.substring(start + 1, end);
						try {
							int fileIndex = Integer.parseInt(numberStr) + 1;
							String incrementedNumber = String.valueOf(fileIndex);
							file4 = file4.substring(0, start + 1) + incrementedNumber + ")" + extension;
						} catch (NumberFormatException e) {
							// 숫자 변환이 실패할 경우 새로운 괄호를 추가
							file4 = file4 + "(1)" + extension;
						}
					} else {
						file4 = file4 + "(1)" + extension;
					}

					file3 = realPath + file4;
					file2nd = new File(file3);
				}

				uploadfile1[1].transferTo(new File(file3));
			}
		}

		dto.setReview_image1(file2);
		dto.setReview_image2(file4);

		if (boardService.insertReview(dto) > 0 && boardService.updateStatus(dto) > 0) { // Transaction_Test, insert2
			result = ResponseEntity.status(HttpStatus.OK).body("상품후기 등록 성공");
			log.info("HttpStatus.OK => " + HttpStatus.OK);
			pservice.updateProductRating();
		} else {
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("상품후기 등록 실패");
			log.info("Insert new Review HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@PostMapping(value = "/review/updateBoard", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
	public ResponseEntity<?> updateBoardReview(ReviewDTO dto) throws IllegalStateException, IOException {
		ResponseEntity<?> result = null;

		String realPath = UploadStorage.directory().toString() + File.separator;
		String file1, file2 = "";
		String file3, file4 = "";

		if (!dto.getUploadfile1()[0].isEmpty()) {
			MultipartFile[] uploadfile1 = dto.getUploadfile1();
			if (uploadfile1 != null && uploadfile1.length > 0
					&& dto.getReview_image1() != UploadStorage.safeFilename(uploadfile1[0])) {
				file1 = realPath + UploadStorage.safeFilename(uploadfile1[0]); // 저장경로 완성
				uploadfile1[0].transferTo(new File(file1)); // 해당경로에 저장(붙여넣기)
				file2 = UploadStorage.safeFilename(uploadfile1[0]);

				dto.setReview_image1(file2);
			}
		} else {
			dto.setReview_image1(dto.getReview_image1());
		}

		if (!dto.getUploadfile2().isEmpty()) {
			MultipartFile uploadfile2 = dto.getUploadfile2();
			if (uploadfile2 != null && dto.getReview_image2() != UploadStorage.safeFilename(uploadfile2)) {
				file3 = realPath + UploadStorage.safeFilename(uploadfile2); // 저장경로 완성
				uploadfile2.transferTo(new File(file3)); // 해당경로에 저장(붙여넣기)
				file4 = UploadStorage.safeFilename(uploadfile2);

				dto.setReview_image2(file4);
			}
		} else {
			dto.setReview_image2(dto.getReview_image2());
		}

		if (boardService.updateBoardReview(dto) > 0) { // Transaction_Test, insert2
			result = ResponseEntity.status(HttpStatus.OK).body("상품후기 수정 성공");
			log.info("HttpStatus.OK => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("상품후기 수정 실패");
			log.info("HttpStatus.BAD_GATEWAY => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/review/reply/{id}")
	public ResponseEntity<?> reviewReplyList(@PathVariable("id") int id, ReviewDTO dto) {
		ResponseEntity<?> result = null;
		dto.setReview_id(id);

		List<ReviewReplyDTO> list = boardService.getReplyList(dto);

		if (list != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(list);
			log.info("Review Reply List HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Review Reply List HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@PostMapping(value = "/review/reply/insert", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> replyInsert(@RequestBody ReviewReplyDTO dto) {

		ResponseEntity<?> result = null;

		if (boardService.insertReply(dto) > 0) {
			result = ResponseEntity.status(HttpStatus.OK).body("상품문의 글작성");
			log.info("Insert new Inquiry HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("상품문의 글작성 실패");
			log.info("Insert new Inquiry HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@PostMapping(value = "/notice/insert", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void noticeInsert(@RequestBody NoticeDTO dto) {
		boardService.insertNotice(dto);
	}

	@PostMapping(value = "/notice/delete", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void noticeDelete(@RequestBody NoticeDTO dto) {
		boardService.deleteNotice(dto);
	}

	@PostMapping(value = "/inquiry/update", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void inquiryUpdate(@RequestBody InquiryDTO dto) {

		if (dto.getAnswer_content() != null) {
			UserDTO user = boardService.getEmail(dto);
			boardService.updateInquiry(dto);
			emailService.sendEmail(user.getUser_email(), dto.getAnswer_content());
		}
	}

	@PostMapping(value = "/inquiry/updateBoard", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void updateBoardInquiry(@RequestBody InquiryDTO dto) {
		boardService.updateBoardInquiry(dto);
	}

//	@PostMapping(value = "/review/updateBoard", consumes = MediaType.APPLICATION_JSON_VALUE)
//	public void updateBoardReview(@RequestBody ReviewDTO dto) {
//		System.out.println(dto);
//		boardService.updateBoardReview(dto);
//	}

	@DeleteMapping(value = "/inquiry/delete/{id}")
	public void inquiryDelete(@PathVariable("id") int id, InquiryDTO dto) {
		dto.setInquiry_id(id);
		boardService.deleteInquiry(dto);
	}

	@PutMapping(value = "/faq/update", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void faqUpdate(@RequestBody FaqDTO dto) {
		boardService.updateFaq(dto);
	}

	@PostMapping(value = "/faq/insert", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void faqInsert(@RequestBody FaqDTO dto) {
		boardService.insertFaq(dto);
	}

	@DeleteMapping(value = "/faq/delete/{id}")
	public void faqDelete(@PathVariable("id") int id, FaqDTO dto) {
		dto.setFaq_id(id);
		boardService.deleteFaq(dto);
	}

	@PostMapping(value = "/review/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> reviewUpdate(HttpSession session, ReviewDTO dto) throws IllegalStateException, IOException {
		String userId = (String) session.getAttribute("loginID");
		if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		ReviewDTO existingReview = new ReviewDTO();
		existingReview.setReview_id(dto.getReview_id());
		existingReview = boardService.getReview(existingReview);
		if (existingReview == null) return ResponseEntity.notFound().build();
		if (boardService.userOwnsOrderDetail(userId, existingReview.getOrder_key(), existingReview.getProduct_id()) < 1) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("리뷰를 수정할 권한이 없습니다.");
		}
		dto.setUser_id(userId);

		ResponseEntity<?> result = null;

		String realPath = UploadStorage.directory().toString() + File.separator;
		String file1, file2 = "";
		String file3, file4 = "";

		MultipartFile[] uploadfile1 = dto.getUploadfile1();
		if (uploadfile1 != null && !uploadfile1[0].isEmpty()
				&& dto.getReview_image1() != UploadStorage.safeFilename(uploadfile1[0])) {
			file1 = realPath + UploadStorage.safeFilename(uploadfile1[0]); // 저장경로 완성
			uploadfile1[0].transferTo(new File(file1)); // 해당경로에 저장(붙여넣기)
			file2 = UploadStorage.safeFilename(uploadfile1[0]);

			dto.setReview_image1(file2);
		} else {
			dto.setReview_image1(dto.getReview_image1());
		}

		MultipartFile uploadfile2 = dto.getUploadfile2();
		if (uploadfile2 != null && !uploadfile2.isEmpty()
				&& dto.getReview_image2() != UploadStorage.safeFilename(uploadfile2)) {
			file3 = realPath + UploadStorage.safeFilename(uploadfile2); // 저장경로 완성
			uploadfile2.transferTo(new File(file3)); // 해당경로에 저장(붙여넣기)
			file4 = UploadStorage.safeFilename(uploadfile2);

			dto.setReview_image2(file4);
		} else {
			dto.setReview_image2(dto.getReview_image2());
		}

		if (boardService.reviewUpdate(dto) > 0) {
			result = ResponseEntity.status(HttpStatus.OK).body("상품후기 작성 완료");
			log.info("Review Insert HttpStatus => " + HttpStatus.BAD_GATEWAY);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("상품후기 작성 실패");
			log.info("Review Insert HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@DeleteMapping(value = "/review/delete/{id}/{order_key}/{product_id}")
	@Transactional
	public ResponseEntity<?> reviewDelete(@PathVariable("id") int id, ReviewDTO dto, HttpServletRequest request) {
		ResponseEntity<?> result = null;

		HttpSession session = request.getSession(false);
		String loggedInUserID = session == null ? null : (String) session.getAttribute("loginID");
		if (loggedInUserID == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

		dto.setUser_id(loggedInUserID);
		dto.setReview_id(id);
		ReviewDTO review = boardService.getReview(dto);
		if (review == null) return ResponseEntity.notFound().build();
		dto.setOrder_key(review.getOrder_key());
		dto.setProduct_id(review.getProduct_id());

		if (boardService.deleteReview(dto) > 0 && boardService.updateStatusDelete(dto) > 0) {
			result = ResponseEntity.status(HttpStatus.OK).body("상품후기 삭제 완료");
			pservice.updateProductRating();
		} else {
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("상품후기 삭제 실패");
		}

		return result;
	}

	@DeleteMapping(value = "/review/reply/delete/{id}")
	public ResponseEntity<?> replyDelete(@PathVariable("id") int id, ReviewReplyDTO dto) {
		ResponseEntity<?> result = null;

		dto.setReply_id(id);

		if (boardService.deleteReply(dto) > 0) {
			result = ResponseEntity.status(HttpStatus.OK).body("댓글 삭제 완료");
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("댓글 삭제 실패");
		}

		return result;
	}

	@GetMapping(value = "/product/search", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> searchProduct(@RequestParam("name") String name) {
		ResponseEntity<?> result = null;

		List<ProductDTO> product;

		if (name != null) {
			product = boardService.getProduct(name);
		} else {
			product = boardService.getAllProducts();
		}

		if (product != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(product);
			log.info("Product Search HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Product Search HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/product/searchByUser", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> searchProductByUser(@RequestParam("user") String userName) {
		ResponseEntity<?> result = null;

		List<OrderProductByUserDTO> product = boardService.getProductByUser(userName);

		if (product != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(product);
			log.info("Product Search HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Product Search HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/product/kind/{category}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> searchProductByKind(@PathVariable("category") String kind) {
		ResponseEntity<?> result = null;

		Map<String, Object> responseData = new HashMap<>();

		List<ProductDTO> product = boardService.getProductByKind(kind);
		Map<String, String> kinds = new HashMap<String, String>();

		for (ProductDTO data : product) {
			kinds.put(data.getProduct_category(), data.getProduct_category());
		}

		responseData.put("product", product);
		responseData.put("kinds", kinds);

		if (product != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(responseData);
			log.info("Product Category HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Product Category HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/product/category/{kind}/{category}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> searchProductByKind(@PathVariable("kind") String kind,
			@PathVariable("category") String category) {
		ResponseEntity<?> result = null;

		Map<String, String> condition = new HashMap<String, String>();
		condition.put("kind", kind);
		condition.put("category", category);

		List<ProductDTO> product = boardService.getProductByCategory(condition);

		if (product != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(product);
			log.info("Product Category HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Product Category HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;
	}

	@GetMapping(value = "/review/detail/{product_id}/{order_key}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> getReviewDetail(ReviewDTO dto) {
		ResponseEntity<?> result = null;

		System.out.println("매개변수 dto 확인: " + dto);

		ReviewDTO review = boardService.getReviewTest(dto);

		if (review != null) {
			result = ResponseEntity.status(HttpStatus.OK).body(review);
			log.info("Get ReviewDetail HttpStatus => " + HttpStatus.OK);
		} else {
			result = ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(null);
			log.info("Get ReviewDetail HttpStatus => " + HttpStatus.BAD_GATEWAY);
		}

		return result;

	}

}
