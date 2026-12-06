package dio.budgeting.application.input;

import dio.budgeting.domain.Category;
import org.springframework.ai.tool.annotation.ToolParam;

public record PersistTransactionInput(
        @ToolParam(description = "A descrição da transação") String description,
        @ToolParam(description = "O valor da transação (em centavos)") long amount,
        @ToolParam(description = "A categoria da transação") Category category) {
}
