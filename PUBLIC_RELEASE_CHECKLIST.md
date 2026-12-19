# Public alpha checklist

- [ ] Verify clean Android build, tests and installation; check unit conversions, rounding, zero inputs and multiple-material calculations against manually calculated examples.
- [x] Remove personal AppSheet reference files and local IDE/build metadata from the current tree. Retain the app's generic sample projects.
- [ ] Owner accepts that previously tracked reference material and device metadata remain reachable in older commits, or prepares a separate clean-history snapshot. Removing tracked files alone does not remove history.
- [ ] Review dependency notices and signing configuration; never commit signing keys.
- [ ] Confirm app ID and update/migration strategy with the maintainer before changing either.
- [ ] Obtain maintainer approval before changing visibility or releasing a signed APK.
