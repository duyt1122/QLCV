package vn.topcv.jobhunter.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.Role;
import vn.topcv.jobhunter.domain.User;
import vn.topcv.jobhunter.domain.response.DashboardStatsDTO;
import vn.topcv.jobhunter.repository.CompanyRepository;
import vn.topcv.jobhunter.repository.JobRepository;
import vn.topcv.jobhunter.repository.ResumeRepository;
import vn.topcv.jobhunter.repository.UserRepository;

class DashboardServiceTest {
	private static final String HR_EMAIL = "hr@example.com";
	private static final long COMPANY_ID = 42L;

	private UserRepository userRepository;
	private JobRepository jobRepository;
	private CompanyRepository companyRepository;
	private ResumeRepository resumeRepository;
	private DashboardService dashboardService;

	@BeforeEach
	void setUp() {
		this.userRepository = mock(UserRepository.class);
		this.jobRepository = mock(JobRepository.class);
		this.companyRepository = mock(CompanyRepository.class);
		this.resumeRepository = mock(ResumeRepository.class);
		this.dashboardService = new DashboardService(this.userRepository, this.jobRepository,
				this.companyRepository, this.resumeRepository);
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(HR_EMAIL, "token"));
	}

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void usesCompanyCreatedByHrWhenUserHasNoAssignedCompany() {
		User hr = new User();
		hr.setEmail(HR_EMAIL);
		Role role = new Role();
		role.setName("HR");
		hr.setRole(role);
		when(this.userRepository.findByEmail(HR_EMAIL)).thenReturn(hr);

		Company company = new Company();
		company.setId(COMPANY_ID);
		company.setName("HR company");
		when(this.companyRepository.findFirstByCreatedByOrderByIdAsc(HR_EMAIL)).thenReturn(company);

		DashboardStatsDTO stats = this.dashboardService.getStats();

		assertEquals("COMPANY", stats.getScope());
		assertEquals("HR company", stats.getCompanyName());
		assertEquals(1, stats.getTotalCompanies());
		verify(this.jobRepository).countByCompany_Id(COMPANY_ID);
		verify(this.resumeRepository).countByJobCompanyId(COMPANY_ID);
	}

	@Test
	void reportsHelpfulErrorWhenHrHasNoAssignedOrCreatedCompany() {
		User hr = new User();
		hr.setEmail(HR_EMAIL);
		Role role = new Role();
		role.setName("HR");
		hr.setRole(role);
		when(this.userRepository.findByEmail(HR_EMAIL)).thenReturn(hr);
		when(this.companyRepository.findFirstByCreatedByOrderByIdAsc(HR_EMAIL)).thenReturn(null);

		IllegalStateException exception = assertThrows(IllegalStateException.class,
				this.dashboardService::getStats);

		assertEquals("Tài khoản HR chưa được gán hoặc chưa tạo doanh nghiệp.", exception.getMessage());
	}
}
