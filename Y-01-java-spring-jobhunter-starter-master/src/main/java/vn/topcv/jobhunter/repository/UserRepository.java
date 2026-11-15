package vn.topcv.jobhunter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import vn.topcv.jobhunter.domain.Company;
import vn.topcv.jobhunter.domain.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
	User findByEmail(String username);

//	User findById(long id);

	boolean existsByemail(String email);

	User findByRefreshTokenAndEmail(String token, String email);

	List<User> findByCompany(Company company);

	long countByCompany_Id(Long companyId);
}
