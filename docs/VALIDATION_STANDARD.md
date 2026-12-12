# Validation Standard

## Structural validation

Request DTOs use Jakarta Bean Validation annotations. The generic command envelope validates
remarks and request-data size. Existing create DTOs validate required names and lengths.

## Method and path validation

Business controllers use `@Validated`. Numeric path identifiers require positive integers;
non-numeric identifiers permit only safe alphanumeric, dot, underscore, and hyphen characters.

## Query validation

`QueryParameterValidator` rejects negative pages, sizes outside 1-100, unsupported sort directions,
non-integer pagination values, and unsafe sort fields.

## Files

File validation rejects missing/empty files, unsafe names, unsupported extensions, oversized files,
and missing content types. It does not claim malware scanning.

## Deferred domain validation

Authentication, password policy, financial rules, workflow transitions, query lifecycle,
reconciliation rules, and report state validation remain in later service phases because those
business implementations are not yet complete.
