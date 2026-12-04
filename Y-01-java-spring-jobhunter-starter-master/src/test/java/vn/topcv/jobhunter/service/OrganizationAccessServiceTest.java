package vn.topcv.jobhunter.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.Job;
import vn.topcv.jobhunter.domain.Resume;
import vn.topcv.jobhunter.domain.Role;
import vn.topcv.jobhunter.domain.User;
import vn.topcv.jobhunter.repository.UserRepository;
import vn.topcv.jobhunter.util.error.PermissionException;

class OrganizationAccessServiceTest {
	private static final String HR_EMAIL = "hr@example.com";
	private UserRepository userRepository;
	private OrganizationAccessService accessService;

	@BeforeEach
	void setUp() {
		this.userRepository = mock(UserRepository.class);
		this.accessService = new OrganizationAccessService(this.userRepository);

		User hr = new User();
		hr.setEmail(HR_EMAIL);
		Role role = new Role();
		role.setName("HR");
		hr.setRole(role);
		when(this.userRepository.findByEmail(HR_EMAIL)).thenReturn(hr);

		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(HR_EMAIL, "token", List.of()));
	}

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void limitsAdminListsAndMutationToRecordsCreatedByCurrentUser() throws Exception {
		Company ownCompany = new Company();
		ownCompany.setCreatedBy(HR_EMAIL);
		Job ownJob = new Job();
		ownJob.setCreatedBy(HR_EMAIL);

		assertNull(this.accessService.scopeCompaniesToCreator(null, false));
		assertNull(this.accessService.scopeJobsToCreator(null, false));
		assertNotNull(this.accessService.scopeResumesToOwnJobs(null));
		assertNotNull(this.accessService.scopeCompaniesToCreator(null, true));
		assertNotNull(this.accessService.scopeJobsToCreator(null, true));
		assertDoesNotThrow(() -> this.accessService.assertCanManageCompany(ownCompany));
		assertDoesNotThrow(() -> this.accessService.assertCanManageJob(ownJob));
	}

	@Test
	@SuppressWarnings("unchecked")
	void filtersResumesByCreatorOfAppliedJob() throws Exception {
		Root<Resume> root = mock(Root.class);
		Path<Object> job = mock(Path.class);
		Path<Object> createdBy = mock(Path.class);
		CriteriaBuilder criteriaBuilder = mock(CriteriaBuilder.class);
		Predicate predicate = mock(Predicate.class);
		when(root.<Object>get("job")).thenReturn(job);
		when(job.<Object>get("createdBy")).thenReturn(createdBy);
		when(criteriaBuilder.equal(createdBy, HR_EMAIL)).thenReturn(predicate);

		Specification<Resume> spec = this.accessService.scopeResumesToOwnJobs(null);

		assertSame(predicate, spec.toPredicate(root, null, criteriaBuilder));
		verify(criteriaBuilder).equal(createdBy, HR_EMAIL);
	}

	@Test
	void rejectsMutationOfRecordsCreatedByAnotherUser() {
		Company otherCompany = new Company();
		otherCompany.setCreatedBy("another@example.com");
		Job otherJob = new Job();
		otherJob.setCreatedBy("another@example.com");

		assertThrows(PermissionException.class, () -> this.accessService.assertCanManageCompany(otherCompany));
		assertThrows(PermissionException.class, () -> this.accessService.assertCanManageJob(otherJob));
	}

	@Test
	void superAdminCanManageRecordsCreatedByOtherUsers() throws Exception {
		User admin = this.userRepository.findByEmail(HR_EMAIL);
		admin.getRole().setName("SUPER_ADMIN");
		Company company = new Company();
		company.setCreatedBy("another@example.com");

		assertDoesNotThrow(() -> this.accessService.assertCanManageCompany(company));
		assertNull(this.accessService.scopeCompaniesToCreator(null, true));
		assertNull(this.accessService.scopeResumesToOwnJobs(null));
	}
}
