package in.nikhilv.demo.error;

import java.time.Instant;
import java.util.Map;

public record ApiError(Instant timestamp, int status, String message,
                       String path, Map<String, String> errors) {
}
