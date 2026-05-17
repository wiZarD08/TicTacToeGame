package game.web.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class WinRatioDTO {
    private final String userUuid;
    private final double winRatio;
}
