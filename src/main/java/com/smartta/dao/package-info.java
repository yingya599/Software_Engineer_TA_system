/**
 * Data Access Objects (DAOs) and the thread-safe CSV file I/O foundation.
 *
 * <p>All persistent state in SmartTA is stored in plain CSV files; there is no
 * database. Every DAO delegates its actual read/write operations to the
 * {@link com.smartta.dao.CsvFileManager} singleton, which serialises all I/O
 * with {@code synchronized} methods to prevent concurrent-access corruption.
 *
 * <p>File locations are centralised in {@link com.smartta.dao.DataPaths} so
 * that the rest of the codebase never contains hard-coded path strings.
 * DAOs auto-create their target file with the correct header row if the file
 * does not yet exist, and silently skip malformed rows rather than aborting.
 */
package com.smartta.dao;
