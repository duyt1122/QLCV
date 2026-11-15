package vn.topcv.jobhunter.domain.response;

public class DashboardStatsDTO {
	private String scope;
	private String companyName;
	private long totalUsers;
	private long totalJobs;
	private long activeJobs;
	private long totalCompanies;
	private long totalResumes;
	private long pendingResumes;
	private long reviewingResumes;
	private long approvedResumes;
	private long rejectedResumes;

	public String getScope() {
		return scope;
	}

	public void setScope(String scope) {
		this.scope = scope;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public long getTotalUsers() {
		return totalUsers;
	}

	public void setTotalUsers(long totalUsers) {
		this.totalUsers = totalUsers;
	}

	public long getTotalJobs() {
		return totalJobs;
	}

	public void setTotalJobs(long totalJobs) {
		this.totalJobs = totalJobs;
	}

	public long getActiveJobs() {
		return activeJobs;
	}

	public void setActiveJobs(long activeJobs) {
		this.activeJobs = activeJobs;
	}

	public long getTotalCompanies() {
		return totalCompanies;
	}

	public void setTotalCompanies(long totalCompanies) {
		this.totalCompanies = totalCompanies;
	}

	public long getTotalResumes() {
		return totalResumes;
	}

	public void setTotalResumes(long totalResumes) {
		this.totalResumes = totalResumes;
	}

	public long getPendingResumes() {
		return pendingResumes;
	}

	public void setPendingResumes(long pendingResumes) {
		this.pendingResumes = pendingResumes;
	}

	public long getReviewingResumes() {
		return reviewingResumes;
	}

	public void setReviewingResumes(long reviewingResumes) {
		this.reviewingResumes = reviewingResumes;
	}

	public long getApprovedResumes() {
		return approvedResumes;
	}

	public void setApprovedResumes(long approvedResumes) {
		this.approvedResumes = approvedResumes;
	}

	public long getRejectedResumes() {
		return rejectedResumes;
	}

	public void setRejectedResumes(long rejectedResumes) {
		this.rejectedResumes = rejectedResumes;
	}
}
