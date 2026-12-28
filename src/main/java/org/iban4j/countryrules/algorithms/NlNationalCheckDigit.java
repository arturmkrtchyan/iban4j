package org.iban4j.countryrules.algorithms;

import org.iban4j.CountryCode;
import org.iban4j.Iban;
import org.iban4j.countryrules.CountryRulesAlgorithm;

/**
 * Netherlands: Mod 11 with weights 10..1 on account number; allow Postbank starting with 000.
 *
 * <p>This rule is not registered by default. Since 1 July 2020, new Dutch IBANs no longer have
 * to pass it, so a valid IBAN can fail this check.
 *
 * @see <a href="https://www.betaalvereniging.nl/en/news/rules-creating-assigning-dutch-ibans-july-2020/">
 *     Dutch Payments Association: Rules for creating and assigning Dutch IBANs</a>
 */
public final class NlNationalCheckDigit implements CountryRulesAlgorithm {
  /**
   * Created instance of Netherlands national check digit validator
   */
  public NlNationalCheckDigit() {
  }

  private static final int[] WEIGHTS = {10, 9, 8, 7, 6, 5, 4, 3, 2, 1};

  @Override
  public CountryCode getCountry() { return CountryCode.NL; }

  @Override
  public boolean validate(Iban iban) {
    final String accountNumber = iban.getAccountNumber();
    if (accountNumber.startsWith("000")) return true; // Postbank heuristic
    // Check for weights boundaries before iterating over account number digits
    if (accountNumber.length() > WEIGHTS.length) return false;
    int sum = 0;
    for (int i = 0; i < accountNumber.length(); i++) {
      char d = accountNumber.charAt(i);
      if (!Character.isDigit(d)) return false;
      sum += (d - '0') * WEIGHTS[i];
    }
    return (sum % 11) == 0;
  }
}
