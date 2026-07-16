import React, { useState } from 'react';
import {
  Box,
  Card,
  CardContent,
  Typography,
  Button,
  Grid,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  List,
  ListItem,
  ListItemText,
  Divider,
  LinearProgress,
} from '@mui/material';
import {
  CreditCard as CreditCardIcon,
  Receipt as ReceiptIcon,
  Upgrade as UpgradeIcon,
  Download as DownloadIcon,
} from '@mui/icons-material';

interface Subscription {
  id: string;
  planName: string;
  status: string;
  billingCycle: string;
  currentPeriodEnd: string;
  price: number;
}

interface Invoice {
  id: string;
  number: string;
  status: string;
  amount: number;
  date: string;
  downloadUrl: string;
}

interface UsageMetrics {
  apiCalls: { used: number; limit: number };
  storage: { used: number; limit: number };
  aiTokens: { used: number; limit: number };
}

interface BillingPageProps {
  subscription: Subscription;
  invoices: Invoice[];
  usage: UsageMetrics;
  plans: Array<{ id: string; name: string; price: number; features: string[] }>;
  onUpgrade: (planId: string) => Promise<void>;
  onCancel: () => Promise<void>;
  onDownloadInvoice: (invoiceId: string) => Promise<void>;
}

const BillingPage: React.FC<BillingPageProps> = ({
  subscription,
  invoices,
  usage,
  plans,
  onUpgrade,
  onCancel,
  onDownloadInvoice,
}) => {
  const [upgradeDialogOpen, setUpgradeDialogOpen] = useState(false);
  const [selectedPlan, setSelectedPlan] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleUpgrade = async () => {
    if (!selectedPlan) return;
    
    setLoading(true);
    try {
      await onUpgrade(selectedPlan);
      setUpgradeDialogOpen(false);
    } catch (error) {
      console.error('Upgrade failed:', error);
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (amount: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
    }).format(amount / 100);
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'paid': return 'success';
      case 'open': return 'warning';
      case 'void': return 'default';
      default: return 'default';
    }
  };

  const getUsagePercentage = (used: number, limit: number) => {
    return Math.min((used / limit) * 100, 100);
  };

  return (
    <Box sx={{ p: 3 }}>
      <Typography variant="h4" gutterBottom>
        Billing & Subscription
      </Typography>

      <Grid container spacing={3}>
        {/* Current Subscription */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Current Subscription
              </Typography>
              
              <Box sx={{ mb: 2 }}>
                <Typography variant="h4" color="primary">
                  {subscription.planName}
                </Typography>
                <Chip
                  label={subscription.status}
                  color={subscription.status === 'active' ? 'success' : 'warning'}
                  size="small"
                  sx={{ mt: 1 }}
                />
              </Box>
              
              <Divider sx={{ my: 2 }} />
              
              <List dense>
                <ListItem>
                  <ListItemText
                    primary="Billing Cycle"
                    secondary={subscription.billingCycle === 'monthly' ? 'Monthly' : 'Yearly'}
                  />
                </ListItem>
                <ListItem>
                  <ListItemText
                    primary="Price"
                    secondary={formatCurrency(subscription.price)}
                  />
                </ListItem>
                <ListItem>
                  <ListItemText
                    primary="Next Renewal"
                    secondary={new Date(subscription.currentPeriodEnd).toLocaleDateString()}
                  />
                </ListItem>
              </List>
              
              <Box sx={{ mt: 2, display: 'flex', gap: 1 }}>
                <Button
                  variant="contained"
                  startIcon={<UpgradeIcon />}
                  onClick={() => setUpgradeDialogOpen(true)}
                >
                  Upgrade Plan
                </Button>
                <Button
                  variant="outlined"
                  color="error"
                  onClick={onCancel}
                >
                  Cancel
                </Button>
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Usage */}
        <Grid item xs={12} md={6}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Usage This Period
              </Typography>
              
              <Box sx={{ mb: 3 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">API Calls</Typography>
                  <Typography variant="body2">
                    {usage.apiCalls.used.toLocaleString()} / {usage.apiCalls.limit.toLocaleString()}
                  </Typography>
                </Box>
                <LinearProgress
                  variant="determinate"
                  value={getUsagePercentage(usage.apiCalls.used, usage.apiCalls.limit)}
                  color={getUsagePercentage(usage.apiCalls.used, usage.apiCalls.limit) > 80 ? 'warning' : 'primary'}
                />
              </Box>
              
              <Box sx={{ mb: 3 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">Storage</Typography>
                  <Typography variant="body2">
                    {usage.storage.used.toLocaleString()} MB / {usage.storage.limit.toLocaleString()} MB
                  </Typography>
                </Box>
                <LinearProgress
                  variant="determinate"
                  value={getUsagePercentage(usage.storage.used, usage.storage.limit)}
                  color={getUsagePercentage(usage.storage.used, usage.storage.limit) > 80 ? 'warning' : 'primary'}
                />
              </Box>
              
              <Box sx={{ mb: 3 }}>
                <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 1 }}>
                  <Typography variant="body2">AI Tokens</Typography>
                  <Typography variant="body2">
                    {usage.aiTokens.used.toLocaleString()} / {usage.aiTokens.limit.toLocaleString()}
                  </Typography>
                </Box>
                <LinearProgress
                  variant="determinate"
                  value={getUsagePercentage(usage.aiTokens.used, usage.aiTokens.limit)}
                  color={getUsagePercentage(usage.aiTokens.used, usage.aiTokens.limit) > 80 ? 'warning' : 'primary'}
                />
              </Box>
            </CardContent>
          </Card>
        </Grid>

        {/* Invoice History */}
        <Grid item xs={12}>
          <Card>
            <CardContent>
              <Typography variant="h6" gutterBottom>
                Invoice History
              </Typography>
              
              <TableContainer>
                <Table>
                  <TableHead>
                    <TableRow>
                      <TableCell>Invoice</TableCell>
                      <TableCell>Date</TableCell>
                      <TableCell>Amount</TableCell>
                      <TableCell>Status</TableCell>
                      <TableCell align="right">Actions</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {invoices.map((invoice) => (
                      <TableRow key={invoice.id}>
                        <TableCell>{invoice.number}</TableCell>
                        <TableCell>{new Date(invoice.date).toLocaleDateString()}</TableCell>
                        <TableCell>{formatCurrency(invoice.amount)}</TableCell>
                        <TableCell>
                          <Chip
                            label={invoice.status}
                            color={getStatusColor(invoice.status) as any}
                            size="small"
                          />
                        </TableCell>
                        <TableCell align="right">
                          <Button
                            size="small"
                            startIcon={<DownloadIcon />}
                            onClick={() => onDownloadInvoice(invoice.id)}
                          >
                            Download
                          </Button>
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </TableContainer>
            </CardContent>
          </Card>
        </Grid>
      </Grid>

      {/* Upgrade Dialog */}
      <Dialog open={upgradeDialogOpen} onClose={() => setUpgradeDialogOpen(false)} maxWidth="md" fullWidth>
        <DialogTitle>Upgrade Your Plan</DialogTitle>
        <DialogContent>
          <Grid container spacing={2} sx={{ mt: 1 }}>
            {plans.map((plan) => (
              <Grid item xs={12} sm={6} md={4} key={plan.id}>
                <Card
                  sx={{
                    cursor: 'pointer',
                    border: selectedPlan === plan.id ? 2 : 1,
                    borderColor: selectedPlan === plan.id ? 'primary.main' : 'grey.300',
                  }}
                  onClick={() => setSelectedPlan(plan.id)}
                >
                  <CardContent>
                    <Typography variant="h6">{plan.name}</Typography>
                    <Typography variant="h4" color="primary">
                      ${plan.price}
                    </Typography>
                    <Typography variant="body2" color="text.secondary" gutterBottom>
                      per month
                    </Typography>
                    <Divider sx={{ my: 1 }} />
                    <List dense>
                      {plan.features.map((feature, index) => (
                        <ListItem key={index} sx={{ py: 0 }}>
                          <ListItemText primary={feature} />
                        </ListItem>
                      ))}
                    </List>
                  </CardContent>
                </Card>
              </Grid>
            ))}
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setUpgradeDialogOpen(false)}>Cancel</Button>
          <Button
            onClick={handleUpgrade}
            disabled={loading || !selectedPlan}
            variant="contained"
          >
            {loading ? 'Processing...' : 'Upgrade'}
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
};

export default BillingPage;
