package vn.topcv.jobhunter.service;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.Job;
import vn.topcv.jobhunter.domain.Resume;
import vn.topcv.jobhunter.domain.User;
import vn.topcv.jobhunter.repository.UserRepository;
import vn.topcv.jobhunter.util.SecurityUtil;
import vn.topcv.jobhunter.util.error.PermissionException;

@Service
public class OrganizationAccessService {
	private final UserRepository userRepository;

	public OrganizationAccessService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public Specification<Company> scopeCompaniesToCreator(Specification<Company> spec, boolean mine)
			throws PermissionException {
		User user = getCurrentUser();
		if (!mine || user == null || isSuperAdmin(user)) {
			return spec;
		}
		Specification<Company> ownerScope = (root, query, criteriaBuilder) ->
				criteriaBuilder.equal(root.get("createdBy"), user.getEmail());
		return spec == null ? ownerScope : spec.and(ownerScope);
	}

	public Specification<Job> scopeJobsToCreator(Specification<Job> spec, boolean mine)
			throws PermissionException {
		User user = getCurrentUser();
		if (!mine || user == null || isSuperAdmin(user)) {
			return spec;
		}
		Specification<Job> ownerScope = (root, query, criteriaBuilder) ->
				criteriaBuilder.equal(root.get("createdBy"), user.getEmail());
		return spec == null ? ownerScope : spec.and(ownerScope);
	}

	public Specification<Resume> scopeResumesToOwnJobs(Specification<Resume> spec)
			throws PermissionException {
		User user = getCurrentUser();
		if (user == null) {
			throw new PermissionException("Bạn cần đăng nhập để xem hồ sơ ứng tuyển.");
		}
		if (isSuperAdmin(user)) {
			return spec;
		}

		Specification<Resume> ownerScope = (root, query, criteriaBuilder) ->
				criteriaBuilder.equal(root.get("job").get("createdBy"), user.getEmail());
		return spec == null ? ownerScope : spec.and(ownerScope);
	}

	public void assertCanManageCompany(Company company) throws PermissionException {
		assertCanManageCreatedBy(company == null ? null : company.getCreatedBy());
	}

	public void assertCanManageJob(Job job) throws PermissionException {
		assertCanManageCreatedBy(job == null ? null : job.getCreatedBy());
	}

	private void assertCanManageCreatedBy(String createdBy) throws PermissionException {
		User user = getCurrentUser();
		if (user == null || (!isSuperAdmin(user) && !user.getEmail().equals(createdBy))) {
			throw new PermissionException("Bạn chỉ được sửa hoặc xóa dữ liệu do chính mình tạo.");
		}
	}

	private User getCurrentUser() throws PermissionException {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
			return null;
		}
		String email = SecurityUtil.getCurrentUserLogin().orElse("");
		if (email.isEmpty()) {
			return null;
		}
		User user = this.userRepository.findByEmail(email);
		if (user == null) {
			throw new PermissionException("Không xác định được tài khoản hiện tại.");
		}
		return user;
	}

	private boolean isSuperAdmin(User user) {
		return user.getRole() != null && "SUPER_ADMIN".equals(user.getRole().getName());
	}
}
