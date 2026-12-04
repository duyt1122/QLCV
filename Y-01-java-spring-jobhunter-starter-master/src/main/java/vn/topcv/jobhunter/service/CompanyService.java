package vn.topcv.jobhunter.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.User;
import vn.topcv.jobhunter.domain.response.ResultPaginationDTO;
import vn.topcv.jobhunter.repository.CompanyRepository;
import vn.topcv.jobhunter.repository.UserRepository;
import vn.topcv.jobhunter.util.error.IdInvalidException;
import vn.topcv.jobhunter.util.error.PermissionException;

@Service
public class CompanyService {

	private final CompanyRepository companyRepository;
	private final UserRepository userRepository;
	private final OrganizationAccessService organizationAccessService;

	public CompanyService(CompanyRepository companyRepository, UserRepository userRepository,
			OrganizationAccessService organizationAccessService) {
		this.companyRepository = companyRepository;
		this.userRepository = userRepository;
		this.organizationAccessService = organizationAccessService;
	}

	public Company createCompany(Company company) {
		return this.companyRepository.save(company);
	}

	public ResultPaginationDTO findAllCompany(Specification<Company> spec, Pageable pageable, boolean mine)
			throws PermissionException {
		Specification<Company> scopedSpec = this.organizationAccessService.scopeCompaniesToCreator(spec, mine);
		Page<Company> pCompany = this.companyRepository.findAll(scopedSpec, pageable);
		ResultPaginationDTO rs = new ResultPaginationDTO();
		ResultPaginationDTO.Meta mt = new ResultPaginationDTO.Meta();

		mt.setPage(pageable.getPageNumber() + 1);
		mt.setPageSize(pageable.getPageSize());

		mt.setPages(pCompany.getTotalPages());
		mt.setTotal(pCompany.getTotalElements());

		rs.setMeta(mt);
		rs.setResult(pCompany.getContent());
		return rs;
	}

	public Optional<Company> getCompanyById(Long id) {
		return this.companyRepository.findById(id);
	}

	public Company updateCompany(Company company) throws PermissionException, IdInvalidException {
		Company currentCompany = this.companyRepository.findById(company.getId())
				.orElseThrow(() -> new IdInvalidException("company not found"));
		this.organizationAccessService.assertCanManageCompany(currentCompany);
		currentCompany.setName(company.getName());
		currentCompany.setDescription(company.getDescription());
		currentCompany.setAddress(company.getAddress());
		currentCompany.setLogo(company.getLogo());

		return this.companyRepository.save(currentCompany);

	}

	public void deleteACompany(Long id) throws PermissionException {
		Optional<Company> com = this.companyRepository.findById(id);
		if (com.isPresent()) {
			this.organizationAccessService.assertCanManageCompany(com.get());
			List<User> users = this.userRepository.findByCompany(com.get());
			this.userRepository.deleteAll(users);
		}
		this.companyRepository.deleteById(id);
	}
}
