#!/bin/bash

# SmartCampus Database Restore Script
# Usage: ./scripts/restore-db.sh <backup_file.sql>

set -e

if [ $# -eq 0 ]; then
    echo "Usage: $0 <backup_file.sql>"
    echo "Example: $0 ./backups/backup_20240101_120000.sql"
    exit 1
fi

BACKUP_FILE="$1"

# Check if backup file exists
if [ ! -f "$BACKUP_FILE" ]; then
    echo "Error: Backup file not found: $BACKUP_FILE"
    exit 1
fi

echo "Warning: This will overwrite the current database!"
echo "Restoring from: $BACKUP_FILE"
read -p "Are you sure? (y/N): " confirm

if [[ ! $confirm =~ ^[Yy]$ ]]; then
    echo "Restore cancelled."
    exit 0
fi

echo "Starting database restore..."

# Execute psql inside the PostgreSQL container
docker exec -i smartcampus-postgres psql -U postgres smartcampus < "$BACKUP_FILE"

# Check if restore was successful
if [ $? -eq 0 ]; then
    echo "Restore completed successfully!"
else
    echo "Restore failed!"
    exit 1
fi

echo "Database restore process completed."
