# Publishing on the Marketplace (HACS)

The Marketplace ships with Home Assistant 2026.11 and is HACS built in. It
reads GitHub repositories only, from the same catalog (`hacs/default`) and the
same `hacs.json` that HACS always used. This file is the checklist for getting
this integration installable, then listed.

## What is already in this repository

| Requirement | Where |
|---|---|
| One integration, in `custom_components/<domain>/` | `custom_components/klikr/` |
| `hacs.json` with a `name` in the repo root | `hacs.json` |
| Manifest keys `domain`, `name`, `documentation`, `issue_tracker`, `codeowners`, `version` | `custom_components/klikr/manifest.json` |
| Brand images, at least a 256x256 `icon.png` | `custom_components/klikr/brand/` (`icon.png`, `icon@2x.png`) |
| HACS validation and hassfest CI | `.github/workflows/validate.yml`, `.github/workflows/hassfest.yml` |
| Install badge (My link) | `README.md` |
| Translations for custom integrations | `custom_components/klikr/translations/en.json` |
| OSI-approved license | `LICENSE` (The Unlicense) |

`requirements` is deliberately empty: `bleak` and `bleak-retry-connector` are
already installed by the `bluetooth` dependency, and the Marketplace only wants
requirements that Home Assistant does not ship itself.

`hacs.json` sets `homeassistant: 2024.6.0`, the first release with
`ConfigEntry.runtime_data`, which `__init__.py` uses. Bump it if you rely on
anything newer.

## Hosting: GitHub

HACS and the Marketplace only read **public** repositories on GitHub. This one
lives at `github.com/thisiswhytheinternetexists/ha-klikr` (remote `github`),
with GitLab kept as a mirror. Only the GitHub copy is installable.

Remaining repository settings, which no file in the repo can express — the
catalog review checks all of them:

```bash
gh repo edit thisiswhytheinternetexists/ha-klikr \
  --description "KlikR KL-001 BLE-to-IR bridge for Home Assistant" \
  --add-topic hacs --add-topic homeassistant --add-topic home-assistant \
  --add-topic integration --add-topic bluetooth --add-topic infrared \
  --enable-issues
```

The description, topics, and Issues toggle have to be set too (browser:
repository page → About → gear icon).

## License

`LICENSE` is The Unlicense: a public-domain dedication, OSI-approved and
detected by GitHub as `unlicense`, so it satisfies the catalog's license check.
It covers this repository's own code. The vendor APK and the artefacts derived
from it (the brand icon, the extracted IR codes, `evidence/`) remain the
vendor's — the dedication cannot relicense them.

```bash
gh repo view thisiswhytheinternetexists/ha-klikr --json license
```

## Release (required for the catalog)

The version users see is the tag of the latest **published release**, and it
must match `version` in `manifest.json` (`0.1.0` right now). A tag alone is not
enough. Without any release, installs still work from the default branch, but
users see a commit hash instead of a version.

```bash
git tag -a v0.1.0 -m "v0.1.0"
git push github v0.1.0
gh release create v0.1.0 --generate-notes
```

Bump both the tag and `manifest.json` `version` for every release.

## Install without the catalog

Any user can add the repository from a link as a custom repository, which needs
a GitHub connection in Home Assistant. That is what the badge in `README.md`
does (`marketplace_repository`, or `hacs_repository` for HA 2026.10 and older).
This path needs the GitHub copy, `hacs.json`, and the folder structure, but not
the license or the catalog review.

## Get into the catalog

For the repository to show up in everyone's Marketplace:

1. Both Actions in `.github/workflows/` pass on the pushed commit, without
   `ignore`.
2. A full GitHub release exists.
3. Fork `hacs/default`, branch from `master`, and add
   `thisiswhytheinternetexists/ha-klikr` to the
   `integration` file (a JSON list, alphabetical order).
4. Open the PR from your own account with the template filled in: latest
   release, passing HACS action run, passing hassfest run.

Review takes months; see the [backlog](https://github.com/hacs/default/pulls).
