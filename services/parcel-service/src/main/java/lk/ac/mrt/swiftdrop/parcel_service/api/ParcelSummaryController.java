package lk.ac.mrt.swiftdrop.parcel_service.api;

import java.time.LocalDate;
import java.time.ZoneId;
import lk.ac.mrt.swiftdrop.contracts.domain.ParcelStatus;
import lk.ac.mrt.swiftdrop.parcel_service.repository.ParcelRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parcels")
public class ParcelSummaryController {
    private final ParcelRepository parcels;
    public ParcelSummaryController(ParcelRepository parcels) { this.parcels = parcels; }
    public record Summary(long today, long outForDelivery, long deliveredToday, long failedToday) {}

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','DISPATCHER')")
    public Summary summary() {
        var zone = ZoneId.of("Asia/Colombo");
        var today = LocalDate.now(zone);
        var start = today.atStartOfDay(zone).toInstant();
        var end = today.plusDays(1).atStartOfDay(zone).toInstant();
        return new Summary(parcels.countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(start, end),
                parcels.countByStatus(ParcelStatus.OUT_FOR_DELIVERY),
                parcels.countByStatusAndUpdatedAtGreaterThanEqualAndUpdatedAtLessThan(ParcelStatus.DELIVERED, start, end),
                parcels.countByStatusAndUpdatedAtGreaterThanEqualAndUpdatedAtLessThan(ParcelStatus.FAILED, start, end));
    }
}
