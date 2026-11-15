package vn.topcv.jobhunter.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.topcv.jobhunter.domain.Resume;
import vn.topcv.jobhunter.util.constant.ResumeStateEnum;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long>, JpaSpecificationExecutor<Resume> {
	long countByStatus(ResumeStateEnum status);

	@Query("select count(r) from Resume r where r.job.company.id = :companyId")
	long countByJobCompanyId(@Param("companyId") Long companyId);

	@Query("select count(r) from Resume r where r.job.company.id = :companyId and r.status = :status")
	long countByJobCompanyIdAndStatus(@Param("companyId") Long companyId,
			@Param("status") ResumeStateEnum status);

	@Query("select count(distinct r.user.id) from Resume r where r.job.company.id = :companyId")
	long countDistinctApplicantsByJobCompanyId(@Param("companyId") Long companyId);
}
