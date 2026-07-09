import { Box, Typography, Button } from '@mui/material';
import type { ReactNode } from 'react';

interface PageHeaderProps {
  title: string;
  subtitle?: string;
  action?: ReactNode;
  actionLabel?: string;
  onAction?: () => void;
  actionIcon?: ReactNode;
}

export default function PageHeader({
  title,
  subtitle,
  action,
  actionLabel,
  onAction,
  actionIcon,
}: PageHeaderProps) {
  return (
    <Box
      sx={{
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        mb: 3,
      }}
    >
      <Box>
        <Typography variant="h4" component="h1" gutterBottom>
          {title}
        </Typography>
        {subtitle && (
          <Typography variant="body1" color="text.secondary">
            {subtitle}
          </Typography>
        )}
      </Box>
      {action || (
        actionLabel &&
        onAction && (
          <Button
            variant="contained"
            startIcon={actionIcon}
            onClick={onAction}
            size="large"
          >
            {actionLabel}
          </Button>
        )
      )}
    </Box>
  );
}
