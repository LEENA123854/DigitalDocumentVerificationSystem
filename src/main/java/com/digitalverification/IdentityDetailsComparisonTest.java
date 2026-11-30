
package com.digitalverification;

import com.digitalverification.service.IdentityDetailsComparisonService;
import com.digitalverification.service.IdentityDetailsComparisonService.ComparisonResult;

public class IdentityDetailsComparisonTest {

    public static void main(String[] args) {

        String ocrText =
                "DOCVERIFY OCR TEST\n" +
                        "Name: Rahul Sharma\n" +
                        "Date of Birth: 12/05/2002\n" +
                        "Document: Sample ID\n" +
                        "Status: Active";

        String enteredName = "Rahul Sharma";
        String enteredDob = "12/06/2002";

        IdentityDetailsComparisonService service =
                new IdentityDetailsComparisonService();

        ComparisonResult result = service.compareDetails(
                ocrText,
                enteredName,
                enteredDob
        );

        System.out.println("===== IDENTITY COMPARISON =====");

        System.out.println(
                "Extracted Name: " + result.getExtractedName()
        );

        System.out.println(
                "Entered Name: " + enteredName
        );

        System.out.println(
                "Name Match: " + result.isNameMatches()
        );

        System.out.println();

        System.out.println(
                "Extracted DOB: " + result.getExtractedDob()
        );

        System.out.println(
                "Entered DOB: " + enteredDob
        );

        System.out.println(
                "DOB Match: " + result.isDobMatches()
        );

        System.out.println();

        System.out.println(
                "All Details Matched: " + result.isAllMatched()
        );

        System.out.println("===============================");
    }
}
