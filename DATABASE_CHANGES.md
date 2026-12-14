# Database changes

The 15-table MySQL 8.0 schema is unchanged. No new columns or mandatory upgrade statements. The existing additive migration creates missing attendance tables and leaves existing definitions intact. It was tested on a disposable partial schema and reapplied, and also run against a fresh full schema. Existing installations with different definitions require separate reconciliation.

The new optional database/seed-demo-data.sql uses synthetic identities and caller-supplied BCrypt hashes. It assumes an empty database and fixed demonstration IDs. Use only in isolation. The app account creation template now requests SELECT, INSERT and UPDATE. It does not revoke privileges from an existing account. No live institutional data was accessed. See SETUP_AND_RUN.md for separate installation and upgrade paths.
