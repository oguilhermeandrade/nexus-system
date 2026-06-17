package br.edu.ads.nexus.controller;
import br.edu.ads.nexus.service.DashboardService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
@Tag(name = "Dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {
    @Autowired private DashboardService service;
    @GetMapping public Map<String,Object> getEstatisticas() { return service.getEstatisticas(); }
}
