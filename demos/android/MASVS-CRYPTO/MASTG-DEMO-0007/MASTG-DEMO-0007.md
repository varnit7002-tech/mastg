---
platform: android
title: Common Uses of Insecure Random APIs
id: MASTG-DEMO-0007
code: [java]
test: MASTG-TEST-0204
---

## Sample

The sample generates four values for different purposes: a session token, a password, a color for the user's avatar, and a password reset code. Each one is generated in its own function so that the purpose of every random value is clear in the code.

{{ MastgTest.kt # MastgTest_reversed.java }}

## Steps

Let's run our @MASTG-TOOL-0110 rule against the reversed code.

{{ ../../../../rules/mastg-android-random-apis-insufficient-entropy.yml }}

{{ run.sh }}

## Observation

The rule has identified three instances in the reversed code where an insecure random number generator is used.

{{ output.txt }}

## Evaluation

The test case fails because the app uses insecure random number generators in security-relevant contexts.

The rule only shows where an insecure API is called, not what the value is used for. Review each finding together with the reversed code to decide whether it's a real issue:

- Line 37 uses `new Random().nextBytes(bytes)` in `generateSessionToken()` to fill the bytes of the session token. The token identifies the logged-in user, so a predictable value could let an attacker guess a valid token. This is a security-relevant use.
- Line 56 uses `random.nextInt(...)` in `generatePassword()` to pick each character of the password. A predictable generator makes the generated password easier to guess. This is a security-relevant use.
- Line 65 uses `Math.random()` in `pickAvatarColor()` to pick one of four colors for the avatar. The value is only used in the UI and has no security impact, so this finding is not a vulnerability in this context.

Line 69 didn't trigger the rule because `generateResetCode()` uses `SecureRandom`, which is a cryptographically secure random number generator.
