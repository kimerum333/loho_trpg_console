package com.loho.trpgconsole.item.importer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.loho.trpgconsole.item.importer.ItemCsvParser.CsvFile;
import com.loho.trpgconsole.item.importer.ItemCsvParser.ParsedItemCsv;

public final class ItemCsvDryRunReporter {

    private ItemCsvDryRunReporter() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: ItemCsvDryRunReporter <inputCsvDirectory> <outputMarkdown>");
        }
        Path inputDirectory = Path.of(args[0]).toAbsolutePath().normalize();
        Path output = Path.of(args[1]).toAbsolutePath().normalize();

        ParsedItemCsv parsed = inspect(inputDirectory);
        Files.createDirectories(output.getParent());
        Files.writeString(output, parsed.reportMarkdown(), StandardCharsets.UTF_8);

        System.out.printf(
                Locale.ROOT,
                "Item CSV dry-run complete: %s%nfiles=%d, records=%d, items=%d, prefixes=%d, relatedPowers=%d, shifted=%d, issues=%d%n",
                output,
                parsed.sourceFiles().size(),
                parsed.csvRecords(),
                parsed.itemRows(),
                parsed.prefixRows(),
                parsed.relatedPowerRows(),
                parsed.shiftedRows(),
                parsed.issues().size()
        );
    }

    public static ParsedItemCsv inspect(Path inputDirectory) throws IOException {
        if (!Files.isDirectory(inputDirectory)) {
            throw new IllegalArgumentException("inputCsvDirectory must be a directory");
        }

        List<CsvFile> files;
        try (var stream = Files.list(inputDirectory)) {
            files = stream
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".csv"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .map(ItemCsvDryRunReporter::readCsvFile)
                    .toList();
        }

        return ItemCsvParser.parse(files);
    }

    private static CsvFile readCsvFile(Path path) {
        try {
            return new CsvFile(path.getFileName().toString(), Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new IllegalStateException("failed to read " + path, exception);
        }
    }
}
