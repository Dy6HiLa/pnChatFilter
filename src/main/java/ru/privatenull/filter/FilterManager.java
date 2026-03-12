package ru.privatenull.filter;

import org.bukkit.configuration.ConfigurationSection;
import ru.privatenull.pnChatFilter;

import java.util.*;
import java.util.regex.Pattern;

public class FilterManager {

    private final pnChatFilter plugin;

    private boolean modeReplace;
    private String replacementChar;

    private boolean ipEnabled;
    private List<String> allowedIps;
    private static final Pattern IP_PATTERN = Pattern.compile(
            "\\b(\\d{1,3})[.,\\s](\\d{1,3})[.,\\s](\\d{1,3})[.,\\s](\\d{1,3})\\b"
    );

    private boolean capsEnabled;
    private int capsMinLength;
    private int capsMaxPercent;

    private boolean utfEnabled;
    private Set<Character> utfAllowedChars;
    private Set<String> allowedLanguages;

    private Map<String, String> replacers;

    private List<String> highTargetWords;
    private List<String> lowTargetWords;
    private List<String> allowedHighTargetWords;

    private List<String> checkedCommandPrefixes;

    public FilterManager(pnChatFilter plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        modeReplace = plugin.getConfig().getString("settings.mode", "replacement").equalsIgnoreCase("replacement");
        replacementChar = plugin.getConfig().getString("settings.replacement", "*");

        ipEnabled = plugin.getConfig().getBoolean("blockIpAddress.enable", true);
        allowedIps = plugin.getConfig().getStringList("blockIpAddress.allowedIps");

        capsEnabled = plugin.getConfig().getBoolean("antiCaps.enable", true);
        capsMinLength = plugin.getConfig().getInt("antiCaps.minLength", 4);
        capsMaxPercent = plugin.getConfig().getInt("antiCaps.maxCapsPercent", 30);

        utfEnabled = plugin.getConfig().getBoolean("blockUtf.enable", true);
        String allowedCharsStr = plugin.getConfig().getString("blockUtf.allowedChars", "");
        utfAllowedChars = new HashSet<>();
        for (char c : allowedCharsStr.toCharArray()) {
            utfAllowedChars.add(c);
        }
        allowedLanguages = new HashSet<>(plugin.getConfig().getStringList("blockUtf.allowedLanguages"));

        replacers = new LinkedHashMap<>();
        ConfigurationSection replacersSection = plugin.getConfig().getConfigurationSection("replacers");
        if (replacersSection != null) {
            for (String key : replacersSection.getKeys(false)) {
                String inChar = replacersSection.getString(key + ".in", "");
                String outChar = replacersSection.getString(key + ".out", "");
                if (!inChar.isEmpty() && !outChar.isEmpty()) {
                    replacers.put(inChar, outChar);
                }
            }
        }

        highTargetWords = new ArrayList<>();
        for (String w : plugin.getConfig().getStringList("bannedWords.highTarget")) {
            highTargetWords.add(w.toLowerCase());
        }
        lowTargetWords = new ArrayList<>();
        for (String w : plugin.getConfig().getStringList("bannedWords.lowTarget")) {
            lowTargetWords.add(w.toLowerCase());
        }
        allowedHighTargetWords = new ArrayList<>();
        for (String w : plugin.getConfig().getStringList("allowedWords.highTarget")) {
            allowedHighTargetWords.add(w.toLowerCase());
        }

        checkedCommandPrefixes = plugin.getConfig().getStringList("checkedCommands");
    }

    public FilterResult checkIp(String message) {
        if (!ipEnabled) return FilterResult.PASS;
        String lower = message.toLowerCase();
        for (String allowed : allowedIps) {
            if (lower.contains(allowed.toLowerCase())) return FilterResult.PASS;
        }
        if (IP_PATTERN.matcher(message).find()) {
            return new FilterResult(FilterResult.Type.IP_BLOCKED, null);
        }
        return FilterResult.PASS;
    }

    public FilterResult checkCaps(String message) {
        if (!capsEnabled) return FilterResult.PASS;
        if (message.length() < capsMinLength) return FilterResult.PASS;

        int letters = 0;
        int upper = 0;
        for (char c : message.toCharArray()) {
            if (Character.isLetter(c)) {
                letters++;
                if (Character.isUpperCase(c)) upper++;
            }
        }
        if (letters == 0) return FilterResult.PASS;
        if ((upper * 100 / letters) > capsMaxPercent) {
            return new FilterResult(FilterResult.Type.CAPS_BLOCKED, message.toLowerCase());
        }
        return FilterResult.PASS;
    }

    public FilterResult checkUtf(String message) {
        if (!utfEnabled) return FilterResult.PASS;
        for (char c : message.toCharArray()) {
            if (!isCharAllowed(c)) {
                return new FilterResult(FilterResult.Type.UTF_BLOCKED, null);
            }
        }
        return FilterResult.PASS;
    }

    private boolean isCharAllowed(char c) {
        if (utfAllowedChars.contains(c)) return true;
        if (allowedLanguages.contains("russian") && c >= '\u0400' && c <= '\u04FF') return true;
        if (allowedLanguages.contains("english") && ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'))) return true;
        if (allowedLanguages.contains("numbers") && c >= '0' && c <= '9') return true;
        if (allowedLanguages.contains("european") && c >= '\u00C0' && c <= '\u024F') return true;
        if (allowedLanguages.contains("punctuation") && isPunctuation(c)) return true;
        if (c == ' ' || c == '\n' || c == '\r' || c == '\t') return true;
        return false;
    }

    private boolean isPunctuation(char c) {
        return ".,!?@#$%^&*()-_=+[]{};:'\"\\|/<>`~ ".indexOf(c) >= 0;
    }

    public FilterResult checkWords(String message) {
        String lower = message.toLowerCase();
        String normalized = applyReplacers(lower);

        for (String allowed : allowedHighTargetWords) {
            if (normalized.contains(allowed) || lower.contains(allowed)) {
                return FilterResult.PASS;
            }
        }

        for (String word : highTargetWords) {
            String normalizedWord = applyReplacers(word);
            if (normalized.contains(normalizedWord) || lower.contains(word)) {
                return new FilterResult(FilterResult.Type.HIGH_TARGET, null);
            }
        }

        for (String word : lowTargetWords) {
            String normalizedWord = applyReplacers(word);
            if (normalized.contains(normalizedWord) || lower.contains(word)) {
                if (modeReplace) {
                    String replaced = replaceWord(message, word, normalizedWord);
                    return new FilterResult(FilterResult.Type.LOW_TARGET, replaced);
                }
                return new FilterResult(FilterResult.Type.LOW_TARGET, null);
            }
        }

        return FilterResult.PASS;
    }

    private String applyReplacers(String input) {
        String result = input;
        for (Map.Entry<String, String> entry : replacers.entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue());
        }
        result = result
                .replace("0", "o")
                .replace("3", "e")
                .replace("4", "a")
                .replace("@", "a")
                .replace("$", "s")
                .replace("1", "i")
                .replace("|", "i")
                .replace("!", "i");
        return result;
    }

    private String replaceWord(String original, String word, String normalizedWord) {
        String replacement = replacementChar.repeat(Math.max(1, word.length()));
        String result = original.replaceAll("(?i)" + Pattern.quote(word), replacement);
        if (result.equals(original)) {
            result = original.replaceAll("(?i)" + Pattern.quote(normalizedWord), replacement);
        }
        return result;
    }

    public String extractCommandArg(String fullCommand) {
        String lower = fullCommand.toLowerCase();
        for (String template : checkedCommandPrefixes) {
            String lowerTemplate = template.toLowerCase();
            if (lowerTemplate.contains("$arg")) {
                String prefix = lowerTemplate.replace("$arg", "").trim();
                if (lower.startsWith(prefix + " ")) {
                    return fullCommand.substring(prefix.length()).trim();
                }
            } else {
                if (lower.startsWith(lowerTemplate)) {
                    int idx = lowerTemplate.length();
                    if (idx < fullCommand.length()) {
                        return fullCommand.substring(idx).trim();
                    }
                    return "";
                }
            }
        }
        return null;
    }

    public boolean isModeReplace() { return modeReplace; }
    public String getReplacementChar() { return replacementChar; }
}
