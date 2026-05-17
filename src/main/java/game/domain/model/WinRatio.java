package game.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class WinRatio {
    private final UUID userUuid;
    private double winRatio;
}
