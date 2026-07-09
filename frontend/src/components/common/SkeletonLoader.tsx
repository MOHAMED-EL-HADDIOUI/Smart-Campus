import { Skeleton, Stack, Box } from '@mui/material';

export function TableSkeleton({ rows = 5 }: { rows?: number }) {
  return (
    <Stack spacing={1}>
      {Array.from({ length: rows }).map((_, i) => (
        <Box key={i} sx={{ display: 'flex', gap: 2 }}>
          <Skeleton variant="text" width="10%" height={40} />
          <Skeleton variant="text" width="30%" height={40} />
          <Skeleton variant="text" width="20%" height={40} />
          <Skeleton variant="text" width="20%" height={40} />
          <Skeleton variant="text" width="20%" height={40} />
        </Box>
      ))}
    </Stack>
  );
}

export function CardSkeleton() {
  return (
    <Stack spacing={1}>
      <Skeleton variant="rectangular" height={100} />
      <Skeleton variant="text" width="60%" />
      <Skeleton variant="text" width="80%" />
    </Stack>
  );
}

export function FormSkeleton({ fields = 4 }: { fields?: number }) {
  return (
    <Stack spacing={2}>
      {Array.from({ length: fields }).map((_, i) => (
        <Skeleton key={i} variant="rectangular" height={56} />
      ))}
    </Stack>
  );
}