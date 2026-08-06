import type { FC } from 'react';
import { Skeleton, Box, Card, CardContent, Grid } from '@mui/material';

interface SkeletonLoaderProps {
  variant?: 'text' | 'circular' | 'rectangular' | 'card' | 'dashboard' | 'table' | 'form';
  count?: number;
  height?: number | string;
  width?: number | string;
}

/**
 * Reusable skeleton loader component for loading states.
 * Provides consistent loading indicators across the application.
 */
const SkeletonLoader: FC<SkeletonLoaderProps> = ({
  variant = 'text',
  count = 1,
  height,
  width,
}) => {
  if (variant === 'dashboard') {
    return (
      <Box sx={{ p: 3 }}>
        {/* Header skeleton */}
        <Skeleton variant="text" width="40%" height={40} sx={{ mb: 2 }} />
        <Skeleton variant="text" width="60%" height={20} sx={{ mb: 4 }} />

        {/* Stats cards skeleton */}
        <Grid container spacing={3} sx={{ mb: 4 }}>
          {[1, 2, 3, 4].map((i) => (
            <Grid item xs={12} sm={6} md={3} key={i}>
              <Card>
                <CardContent>
                  <Skeleton variant="circular" width={40} height={40} sx={{ mb: 2 }} />
                  <Skeleton variant="text" width="60%" height={24} />
                  <Skeleton variant="text" width="40%" height={32} />
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>

        {/* Content skeleton */}
        <Grid container spacing={3}>
          <Grid item xs={12} md={8}>
            <Card>
              <CardContent>
                <Skeleton variant="text" width="30%" height={24} sx={{ mb: 2 }} />
                {[1, 2, 3].map((i) => (
                  <Skeleton key={i} variant="text" width="100%" height={48} />
                ))}
              </CardContent>
            </Card>
          </Grid>
          <Grid item xs={12} md={4}>
            <Card>
              <CardContent>
                <Skeleton variant="text" width="40%" height={24} sx={{ mb: 2 }} />
                {[1, 2, 3].map((i) => (
                  <Skeleton key={i} variant="text" width="100%" height={48} />
                ))}
              </CardContent>
            </Card>
          </Grid>
        </Grid>
      </Box>
    );
  }

  if (variant === 'table') {
    return (
      <Box>
        <Skeleton variant="text" width="100%" height={56} sx={{ mb: 1 }} />
        {Array.from({ length: count }).map((_, i) => (
          <Skeleton key={i} variant="text" width="100%" height={52} sx={{ mb: 0.5 }} />
        ))}
      </Box>
    );
  }

  if (variant === 'card') {
    return (
      <Grid container spacing={3}>
        {Array.from({ length: count }).map((_, i) => (
          <Grid item xs={12} sm={6} md={4} key={i}>
            <Card>
              <CardContent>
                <Skeleton variant="circular" width={40} height={40} sx={{ mb: 2 }} />
                <Skeleton variant="text" width="70%" height={24} />
                <Skeleton variant="text" width="100%" height={16} />
                <Skeleton variant="text" width="100%" height={16} />
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
    );
  }

  if (variant === 'form') {
    return (
      <Box>
        {[1, 2, 3, 4].map((i) => (
          <Box key={i} sx={{ mb: 3 }}>
            <Skeleton variant="text" width="30%" height={20} sx={{ mb: 1 }} />
            <Skeleton variant="rectangular" width="100%" height={56} />
          </Box>
        ))}
        <Skeleton variant="rectangular" width="120px" height={36} />
      </Box>
    );
  }

  return (
    <Box>
      {Array.from({ length: count }).map((_, i) => (
        <Skeleton
          key={i}
          variant={variant}
          width={width}
          height={height}
          sx={{ mb: 1 }}
        />
      ))}
    </Box>
  );
};

export default SkeletonLoader;
