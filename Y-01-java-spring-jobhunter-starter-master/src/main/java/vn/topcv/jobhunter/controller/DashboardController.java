package vn.topcv.jobhunter.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import vn.topcv.jobhunter.domain.response.DashboardStatsDTO;
import vn.topcv.jobhunter.service.DashboardService;
import vn.topcv.jobhunter.util.annotation.ApiMessage;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
	private final DashboardService dashboardService;

	public DashboardController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	@GetMapping("/stats")
	@ApiMessage("Fetch dashboard statistics")
	public ResponseEntity<DashboardStatsDTO> getStats() {
		return ResponseEntity.ok(this.dashboardService.getStats());
	}
}
