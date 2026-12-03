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

`requirements` is deliberately empty: `bleak` and `bleak-retry-connector` are
already installed by the `bluetooth` dependency, and the Marketplace only wants
requirements that Home Assistant does not ship itself.

`hacs.json` sets `homeassistant: 2024.6.0`, the first release with
`ConfigEntry.runtime_data`, which `__init__.py` uses. Bump it if you rely on
anything newer.

## Blocker: this repository lives on GitLab

HACS and the Marketplace only read **public GitHub** repositories. The current
remote is `git@gitlab.com:tiwtie/ha-klikr.git`, so nothing here is installable
until a GitHub copy exists. It does not have to be the only remote; GitLab can
stay as a mirror.

```bash
# with the GitHub CLI, from the repo root
gh repo create flix/ha-klikr --public \
  --description "KlikR KL-001 BLE-to-IR bridge for Home Assistant" \
  --source . --remote github
git push github main

# the catalog review checks all three
gh repo edit flix/ha-klikr \
  --add-topic hacs --add-topic homeassistant --add-topic home-assistant \
  --add-topic integration --add-topic bluetooth --add-topic infrared \
  --enable-issues
```

Without `gh`: create an empty public repository in the browser, then
`git remote add github git@github.com:flix/ha-klikr.git && git push github main`,
and set description, topics, and issues in the repository settings.

If the GitHub owner is not `flix`, update `documentation`, `issue_tracker`, and
`codeowners` in `manifest.json`, the My-link in `README.md`, and the commands
above.

## License (required for the catalog)

The catalog review only accepts a license GitHub can identify and OSI approves.
There is no `LICENSE` file yet. MIT is the usual choice for custom components:

```bash
gh repo view flix/ha-klikr --json license   # after adding the file
```

Add `LICENSE` (MIT, Apache-2.0, GPL-3.0, ...), commit, and push.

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
3. Fork `hacs/default`, branch from `master`, and add `flix/klikr` to the
   `integration` file (a JSON list, alphabetical order).
4. Open the PR from your own account with the template filled in: latest
   release, passing HACS action run, passing hassfest run.

Review takes months; see the [backlog](https://github.com/hacs/default/pulls).
