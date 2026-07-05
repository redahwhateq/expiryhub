# ExpiryHub Play release checklist

- [ ] Replace the privacy-policy contact placeholder with the real support email.
- [ ] Publish `play/privacy-policy/index.html` on a stable HTTPS URL.
- [ ] Create the private upload keystore and `keystore.properties`; back both up securely.
- [ ] Run `./gradlew test lint bundleRelease`.
- [ ] Confirm `app-release.aab` is signed and upload it to Internal testing first.
- [ ] Upload app icon (512×512), feature graphic (1024×500), phone screenshots, and listing text.
- [ ] Enter the answers from `data-safety.md` and `play-console-answers.md`.
- [ ] Add testers and complete internal testing.
- [ ] Review automated pre-launch report: crashes, ANRs, accessibility, security, and screenshots.
- [ ] Resolve warnings before production rollout.
- [ ] Save Play App Signing and upload certificates outside the repository.
