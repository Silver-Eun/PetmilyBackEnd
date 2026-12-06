package com.petmily.pagination;

import lombok.Data;

import java.util.Set;

@Data
public class SearchCriteria extends Criteria {
	private static final Set<String> ALLOWED_SEARCH_TYPES = Set.of(
			"product_name", "product_id", "product_description", "pimage_id",
			"order_key", "order_detail_key", "user_id");

	private String searchType = "all";
	private String keyword;
	private String[] check;

	public void setSearchType(String searchType) {
		this.searchType = ALLOWED_SEARCH_TYPES.contains(searchType) ? searchType : "all";
	}
}
