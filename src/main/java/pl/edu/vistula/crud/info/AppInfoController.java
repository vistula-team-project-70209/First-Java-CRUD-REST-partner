package pl.edu.vistula.crud.info;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
@Tag(name = "Application Info", description = "Application metadata endpoint")
public class AppInfoController {

    private final String studentId;
    private final String applicationName;
    private final String version;

    public AppInfoController(
            @Value("${app.student-id}") String studentId,
            @Value("${spring.application.name}") String applicationName,
            @Value("${app.version}") String version) {
        this.studentId = studentId;
        this.applicationName = applicationName;
        this.version = version;
    }

    @GetMapping
    @Operation(summary = "Get application info", description = "Returns studentId, applicationName, and version.")
    public AppInfoResponse getInfo() {
        return new AppInfoResponse(studentId, applicationName, version);
    }
}
