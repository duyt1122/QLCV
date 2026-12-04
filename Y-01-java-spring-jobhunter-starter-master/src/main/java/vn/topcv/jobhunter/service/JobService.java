package vn.topcv.jobhunter.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.Job;
import vn.topcv.jobhunter.domain.Skill;
import vn.topcv.jobhunter.domain.response.ResultPaginationDTO;
import vn.topcv.jobhunter.domain.response.job.ResCreateJobDTO;
import vn.topcv.jobhunter.domain.response.job.ResUpdateJobDTO;
import vn.topcv.jobhunter.repository.CompanyRepository;
import vn.topcv.jobhunter.repository.JobRepository;
import vn.topcv.jobhunter.repository.SkillRepository;
import vn.topcv.jobhunter.util.error.PermissionException;

@Service
public class JobService {

	private final SkillRepository skillRepository;
	private final JobRepository jobRepository;
	private final CompanyRepository companyRepository;
	private final OrganizationAccessService organizationAccessService;

	public JobService(SkillRepository skillRepository, JobRepository jobRepository,
			CompanyRepository companyRepository, OrganizationAccessService organizationAccessService) {
		this.jobRepository = jobRepository;
		this.skillRepository = skillRepository;
		this.companyRepository = companyRepository;
		this.organizationAccessService = organizationAccessService;
	}

	public ResCreateJobDTO create(Job j) {
		// check skill
		if (j.getSkills() != null) {
			List<Long> reqSkills = j.getSkills().stream().map(x -> x.getId()).collect(Collectors.toList());

			List<Skill> dbSkills = this.skillRepository.findByIdIn(reqSkills);
			j.setSkills(dbSkills);
		}
		// ckeck company
		if (j.getCompany() != null) {
			Optional<Company> compaOptional = this.companyRepository.findById(j.getCompany().getId());
			if (compaOptional.isPresent()) {
				j.setCompany(compaOptional.get());
			}
		}
		// create job
		Job currentJob = this.jobRepository.save(j);

		// convert response

		ResCreateJobDTO dto = new ResCreateJobDTO();
		dto.setId(currentJob.getId());
		dto.setName(currentJob.getName());
		dto.setSalary(currentJob.getSalary());
		dto.setQuanlity(currentJob.getQuantity());
		dto.setLocation(currentJob.getLocation());
		dto.setLevel(currentJob.getLevel());
		dto.setStartDate(currentJob.getStartDate());
		dto.setEndDate(currentJob.getEndDate());
		dto.setActive(currentJob.isActive());
		dto.setCreatedAt(currentJob.getCreatedAt());
		dto.setCreatedBy(currentJob.getCreatedBy());

		if (currentJob.getSkills() != null) {
			List<String> skills = currentJob.getSkills().stream().map(item -> item.getName())
					.collect(Collectors.toList());
			dto.setSkills(skills);
		}
		return dto;
	}

	public Optional<Job> fetchJobById(long id) {
		return this.jobRepository.findById(id);
	}

	public ResUpdateJobDTO update(Job j, Job jobInDB) throws PermissionException {
		this.organizationAccessService.assertCanManageJob(jobInDB);
		// check skills
		if (j.getSkills() != null) {
			List<Long> reqSkills = j.getSkills().stream().map(x -> x.getId()).collect(Collectors.toList());
			List<Skill> dbSkills = this.skillRepository.findByIdIn(reqSkills);

			jobInDB.setSkills(dbSkills);
		}
		// ckeck company
		if (j.getCompany() != null) {
			Optional<Company> compaOptional = this.companyRepository.findById(j.getCompany().getId());
			if (compaOptional.isPresent()) {
				jobInDB.setCompany(compaOptional.get());
			}
		}
		// update current infor
		jobInDB.setName(j.getName());
		jobInDB.setSalary(j.getSalary());
		jobInDB.setQuantity(j.getQuantity());
		jobInDB.setLocation(j.getLocation());
		jobInDB.setLevel(j.getLevel());
		jobInDB.setStartDate(j.getStartDate());
		jobInDB.setEndDate(j.getEndDate());
		jobInDB.setActive(j.isActive());
		// update job
		Job currentJob = this.jobRepository.save(jobInDB);
		// convert reponse
		ResUpdateJobDTO dto = new ResUpdateJobDTO();
		dto.setId(currentJob.getId());
		dto.setName(currentJob.getName());
		dto.setSalary(currentJob.getSalary());
		dto.setQuanlity(currentJob.getQuantity());
		dto.setLocation(currentJob.getLocation());
		dto.setLevel(currentJob.getLevel());
		dto.setStartDate(currentJob.getStartDate());
		dto.setEndDate(currentJob.getEndDate());
		dto.setUpdatedAt(currentJob.getUpdatedAt());
		dto.setUpdatedBy(currentJob.getUpdatedBy());

		if (currentJob.getSkills() != null) {
			List<String> skills = currentJob.getSkills().stream().map(x -> x.getName()).collect(Collectors.toList());
			dto.setSkills(skills);
		}
		return dto;

	}

	public ResultPaginationDTO fetchAll(Specification<Job> spec, Pageable pageable, boolean mine)
			throws PermissionException {
		Specification<Job> scopedSpec = this.organizationAccessService.scopeJobsToCreator(spec, mine);
		Page<Job> pageJob = this.jobRepository.findAll(scopedSpec, pageable);
		ResultPaginationDTO rs = new ResultPaginationDTO();
		ResultPaginationDTO.Meta mt = new ResultPaginationDTO.Meta();

		mt.setPage(pageable.getPageNumber() + 1);
		mt.setPageSize(pageable.getPageSize());

		mt.setPages(pageJob.getTotalPages());
		mt.setTotal(pageJob.getTotalElements());

		rs.setMeta(mt);
		rs.setResult(pageJob.getContent());

		return rs;

	}

	public void delete(Job job) throws PermissionException {
		this.organizationAccessService.assertCanManageJob(job);
		this.jobRepository.delete(job);
	}

}
