package com.prathviraj.expensetracker.ai;

import com.prathviraj.expensetracker.dto.CategoryTotal;
import com.prathviraj.expensetracker.dto.ParsedExpense;
import com.prathviraj.expensetracker.exception.BadInputException;
import com.prathviraj.expensetracker.model.Category;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Works with no API key: regex and keyword rules. Also the safe fallback for summaries. */
@Component
@ConditionalOnProperty(name = "ai.provider", havingValue = "rules", matchIfMissing = true)
public class RuleBasedAssistant implements AiAssistant {

    private static final Pattern CURRENCY_AMOUNT =
            Pattern.compile("(?:\u20B9|rs\\.?|inr)\\s*(\\d{1,9}(?:\\.\\d{1,2})?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ANY_AMOUNT = Pattern.compile("(\\d{1,9}(?:\\.\\d{1,2})?)");

    private static final Map<Category, List<String>> KEYWORDS = new LinkedHashMap<>();

    static {
        KEYWORDS.put(Category.FOOD, List.of("swiggy", "zomato", "restaurant", "breakfast", "lunch", "dinner",
                "coffee", "tea", "grocery", "groceries", "food", "pizza", "snacks"));
        KEYWORDS.put(Category.TRANSPORT, List.of("uber", "ola", "rapido", "metro", "bus", "fuel", "petrol",
                "diesel", "auto", "taxi", "cab", "train"));
        KEYWORDS.put(Category.SHOPPING, List.of("amazon", "flipkart", "myntra", "shopping", "clothes", "shoes"));
        KEYWORDS.put(Category.BILLS, List.of("electricity", "rent", "wifi", "internet", "recharge", "bill", "water"));
        KEYWORDS.put(Category.ENTERTAINMENT, List.of("movie", "netflix", "spotify", "game", "concert"));
        KEYWORDS.put(Category.HEALTH, List.of("doctor", "medicine", "pharmacy", "hospital", "gym"));
        KEYWORDS.put(Category.EDUCATION, List.of("course", "book", "books", "fees", "tuition", "udemy", "coursera"));
    }

    @Override
    public ParsedExpense parse(String text, LocalDate today) {
        // "1,200" -> "1200": drop thousands separators only
        String normalized = text.replaceAll("(?<=\\d),(?=\\d{3})", "");

        BigDecimal amount = findAmount(normalized);
        String lower = normalized.toLowerCase(Locale.ROOT);

        LocalDate date = today;
        if (lower.contains("day before yesterday")) {
            date = today.minusDays(2);
        } else if (lower.contains("yesterday")) {
            date = today.minusDays(1);
        }

        String description = text.trim();
        if (description.length() > 200) {
            description = description.substring(0, 200);
        }
        return new ParsedExpense(description, amount, detectCategory(lower), date);
    }

    private static BigDecimal findAmount(String text) {
        Matcher m = CURRENCY_AMOUNT.matcher(text);
        if (!m.find()) {
            m = ANY_AMOUNT.matcher(text);
            if (!m.find()) {
                throw new BadInputException("Could not find an amount in: " + text);
            }
        }
        BigDecimal amount = new BigDecimal(m.group(1)).setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() <= 0) {
            throw new BadInputException("Amount must be greater than zero");
        }
        return amount;
    }

    private static Category detectCategory(String lowerText) {
        for (Map.Entry<Category, List<String>> entry : KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (Pattern.compile("\\b" + keyword + "\\b").matcher(lowerText).find()) {
                    return entry.getKey();
                }
            }
        }
        return Category.OTHER;
    }

    @Override
    public String summarize(String month, List<CategoryTotal> totals, BigDecimal total) {
        return basicSummary(month, totals, total);
    }

    /** Plain template summary, also used when the AI provider is unavailable. */
    static String basicSummary(String month, List<CategoryTotal> totals, BigDecimal total) {
        if (totals.isEmpty()) {
            return "No expenses recorded for " + month + ".";
        }
        CategoryTotal top = totals.stream()
                .max((a, b) -> a.total().compareTo(b.total()))
                .orElseThrow();
        BigDecimal percent = top.total().multiply(BigDecimal.valueOf(100))
                .divide(total, 0, RoundingMode.HALF_UP);
        String name = top.category().name().charAt(0) + top.category().name().substring(1).toLowerCase(Locale.ROOT);
        return String.format(Locale.ROOT,
                "In %s you spent %s across %d categories. Your biggest category is %s at %s (%s%% of the total).",
                month, total.setScale(2, RoundingMode.HALF_UP), totals.size(), name,
                top.total().setScale(2, RoundingMode.HALF_UP), percent);
    }
}
