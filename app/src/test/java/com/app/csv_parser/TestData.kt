package com.app.csv_parser

object TestData {

    const val EMPTY_CSV = ""

    const val HEADER = "\"First name\",\"Sur name\",\"Issue count\",\"Date of birth\",\"avatar\"\n"

    const val VALID_CSV = HEADER +
            "\"Theo\",\"Jansen\",5,\"1978-01-02T00:00:00\",\"https://api.multiavatar.com/2cdf5db9b4dee297b7.png\"\n" +
            "\"Fiona\",\"de Vries\",7,\"1950-11-12T00:00:00\",\"https://api.multiavatar.com/b9339cb9e7a833cd5e.png\"\n" +
            "\"Petra\",\"Boersma\",1,\"2001-04-20T00:00:00\",\"https://api.multiavatar.com/2672c49d6099f87274.png\"\n"


    //A comma inside quotes and escaped quotes ("") in one row
    const val QUOTED_VALUES_CSV = HEADER +
            "\"Theo \"\"T\"\"\",\"de Vries, Jr\",5,\"1978-01-02\",\"\"\n"


    //valid rows with broken / invalid ones
    const val BROKEN_ROWS_CSV = HEADER +
            "\"Theo\",\"Jansen\",5,\"1978-01-02T00:00:00\",\"\"\n" +
            "\"Missing,\"Quote\",3,\"1980-01-01\",\"\"\n" +
            "Stray\",Quote,3,\"1980-01-01\",\"\"\n" +
            "\"Unclosed,3,1980-01-01,\n" +
            "\"Too\",\"Few\",4\n" +
            "\"Not\",\"Number\",abc,\"1980-01-01\",\"\"\n" +
            "\"Decimal\",\"Count\",5.0,\"1980-01-01\",\"\"\n" +
            "\"Negative\",\"Count\",-1,\"1980-01-01\",\"\"\n" +
            "\"Bad\",\"Date\",2,\"1978-02-30T00:00:00\",\"\"\n" +
            "\"\",\"NoFirstName\",2,\"1980-01-01\",\"\"\n" +
            "\"Petra\",\"Boersma\",1,\"2001-04-20\",\"not a url\"\n"


    //Semicolon separator, file marker at the start, Windows line endings (CRLF) and a blank line
    const val SEMICOLON_FILE_MARKER_CRLF_CSV =
        "\uFEFF\"First name\";\"Sur name\";\"Issue count\";\"Date of birth\";\"avatar\"\r\n" +
                "\"Theo\";\"de Vries, Jr\";5;\"1978-01-02T00:00:00\";\"\"\r\n" +
                "\r\n" +
                "\"Petra\";\"Boersma\";1;\"2001-04-20\";\"\""


    //Quoted values that contain line breaks
    const val MULTI_LINE_CSV = HEADER +
            "\"Anna\",\"Bakker\nSmit\",3,\"1990-05-05\",\"\"\n" +
            "\"Fiona\",\"de Vries\",7,\"1950-11-12\",\"\"\n" +
            "\"Petra\",\"Boer\r\n\r\nsma\",1,\"2001-04-20\",\"\"\n"


    //Theo's closing quote is missing; a real multi-line row follows it
    const val MISSING_CLOSING_QUOTE_CSV = HEADER +
            "\"Theo,\"Jansen\",5,\"1978-01-02\",\"\"\n" +
            "\"Anna\",\"Bakker\nSmit\",3,\"1990-05-05\",\"\"\n" +
            "\"Petra\",\"Boersma\",1,\"2001-04-20\",\"\"\n"


    //The last row's quote is never closed
    const val UNCLOSED_QUOTE_AT_END_CSV = HEADER +
            "\"Fiona\",\"de Vries\",7,\"1950-11-12\",\"\"\n" +
            "\"Petra,\"Boersma\",1,\"2001-04-20\",\"\""


    //A value with 4 line breaks inside: over the limit of MAX_EXTRA_LINES (3)
    const val TOO_MANY_LINES_CSV = HEADER +
            "\"Anna\",\"a\nb\nc\nd\ne\",3,\"1990-05-05\",\"\"\n" +
            "\"Fiona\",\"de Vries\",7,\"1950-11-12\",\"\"\n"


    //Columns in a different order, plus an extra "ID" column
    const val REORDERED_COLUMNS_CSV =
        "\"Date of birth\",\"ID\",\"Sur name\",\"avatar\",\"Issue count\",\"First name\"\n" +
                "\"1978-01-02T00:00:00\",42,\"Jansen\",\"\",5,\"Theo\"\n"

    //Sur name, date of birth and avatar columns are missing
    const val MISSING_COLUMNS_CSV = "\"First name\",\"Issue count\"\n\"Theo\",5\n"

    //identical valid rows, to check batching
    val FIVE_ROWS_CSV = HEADER + "\"A\",\"B\",1,\"1990-01-01\",\"\"\n".repeat(5)
}