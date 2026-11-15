package vn.topcv.jobhunter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import vn.topcv.jobhunter.domain.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long>, JpaSpecificationExecutor<Role> {

	boolean existsByName(String name);

	Role findByName(String name);

	@EntityGraph(attributePaths = "permissions")
	@Query("select distinct r from Role r left join r.users u "
			+ "where r.name = 'SUPER_ADMIN' or u.company is not null")
	List<Role> findDashboardEligibleRoles();
}
