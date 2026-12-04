package vn.topcv.jobhunter.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.User;
import vn.topcv.jobhunter.domain.response.DashboardStatsDTO;
import vn.topcv.jobhunter.repository.CompanyRepository;
import vn.topcv.jobhunter.repository.JobRepository;
import vn.topcv.jobhunter.repository.ResumeRepository;
import vn.topcv.jobhunter.repository.UserRepository;
import vn.topcv.jobhunter.util.SecurityUtil;
import vn.topcv.jobhunter.util.constant.ResumeStateEnum;

@Service
public class DashboardService {
	private final UserRepository userRepository;
	private final JobRepository jobRepository;
	private final CompanyRepository companyRepository;
	private final ResumeRepository resumeRepository;

	public DashboardService(UserRepository userRepository, JobRepository jobRepository,
			CompanyRepository companyRepository, ResumeRepository resumeRepository) {
		this.userRepository = userRepository;
		this.jobRepository = jobRepository;
		this.companyRepository = companyRepository;
		this.resumeRepository = resumeRepository;
	}

	@Transactional(readOnly = true)
	public DashboardStatsDTO getStats() {
		String email = SecurityUtil.getCurrentUserLogin().orElse("");
		User currentUser = this.userRepository.findByEmail(email);
		if (currentUser == null) {
			throw new IllegalStateException("Không xác định được tài khoản hiện tại để tải thống kê.");
		}

		if (currentUser.getRole() != null && "SUPER_ADMIN".equals(currentUser.getRole().getName())) {
			return this.getSystemStats();
		}

		Company company = currentUser.getCompany();
		if (company == null) {
			company = this.companyRepository.findFirstByCreatedByOrderByIdAsc(currentUser.getEmail());
		}
		if (company == null) {
			throw new IllegalStateException("Tài khoản HR chưa được gán hoặc chưa tạo doanh nghiệp.");
		}
		return this.getCompanyStats(company);
	}

	private DashboardStatsDTO getSystemStats() {
		DashboardStatsDTO stats = new DashboardStatsDTO();
		stats.setScope("SYSTEM");
		stats.setTotalUsers(this.userRepository.count());
		stats.setTotalJobs(this.jobRepository.count());
		stats.setActiveJobs(this.jobRepository.countByActiveTrue());
		stats.setTotalCompanies(this.companyRepository.count());
		stats.setTotalResumes(this.resumeRepository.count());
		stats.setPendingResumes(this.resumeRepository.countByStatus(ResumeStateEnum.PENDING));
		stats.setReviewingResumes(this.resumeRepository.countByStatus(ResumeStateEnum.REVIEWING));
		stats.setApprovedResumes(this.resumeRepository.countByStatus(ResumeStateEnum.APPROVED));
		stats.setRejectedResumes(this.resumeRepository.countByStatus(ResumeStateEnum.REJECTED));
		return stats;
	}

	private DashboardStatsDTO getCompanyStats(Company company) {
		Long companyId = company.getId();
		DashboardStatsDTO stats = new DashboardStatsDTO();
		stats.setScope("COMPANY");
		stats.setCompanyName(company.getName());
		stats.setTotalUsers(this.resumeRepository.countDistinctApplicantsByJobCompanyId(companyId));
		stats.setTotalJobs(this.jobRepository.countByCompany_Id(companyId));
		stats.setActiveJobs(this.jobRepository.countByCompany_IdAndActiveTrue(companyId));
		stats.setTotalCompanies(1);
		stats.setTotalResumes(this.resumeRepository.countByJobCompanyId(companyId));
		stats.setPendingResumes(
				this.resumeRepository.countByJobCompanyIdAndStatus(companyId, ResumeStateEnum.PENDING));
		stats.setReviewingResumes(
				this.resumeRepository.countByJobCompanyIdAndStatus(companyId, ResumeStateEnum.REVIEWING));
		stats.setApprovedResumes(
				this.resumeRepository.countByJobCompanyIdAndStatus(companyId, ResumeStateEnum.APPROVED));
		stats.setRejectedResumes(
				this.resumeRepository.countByJobCompanyIdAndStatus(companyId, ResumeStateEnum.REJECTED));
		return stats;
	}
}
