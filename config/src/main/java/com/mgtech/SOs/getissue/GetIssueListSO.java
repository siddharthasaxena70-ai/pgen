package com.mgtech.SOs.getissue;

import java.util.ArrayList;
import java.util.List;

public class GetIssueListSO {
	public List<GetIssueSO> getissueSO = new ArrayList<GetIssueSO>();

	public List<GetIssueSO> getGetissueSO() {
		return getissueSO;
	}

	public void setGetissueSO(List<GetIssueSO> getissueSO) {
		this.getissueSO = getissueSO;
	}

}
