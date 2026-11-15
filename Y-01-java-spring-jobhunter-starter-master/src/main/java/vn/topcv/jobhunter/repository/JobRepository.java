package vn.topcv.jobhunter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import vn.topcv.jobhunter.domain.Job;
import vn.topcv.jobhunter.domain.Skill;

@Repository
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    List<Job> findBySkillsIn(List<Skill> skills);

    long countByActiveTrue();

    long countByCompany_Id(Long companyId);

    long countByCompany_IdAndActiveTrue(Long companyId);
}
