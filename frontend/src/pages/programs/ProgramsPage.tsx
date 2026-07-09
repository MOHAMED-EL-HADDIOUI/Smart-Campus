import { useQuery } from '@tanstack/react-query';
import type { GridColDef } from '@mui/x-data-grid';
import { programsApi, departmentsApi } from '../../api/endpoints';
import { buildCrudApiFactory } from '../../api/crudFactory';
import CrudListPage from '../../components/common/CrudListPage';
import ProgramForm from './ProgramForm';
import type { Program } from '../../types';
import { format } from 'date-fns';

const programsCrudApi = buildCrudApiFactory<Program, { titre: string; departementId: number }>('/filieres');

const columns: GridColDef[] = [
  { field: 'id', headerName: 'ID', width: 80 },
  { field: 'titre', headerName: 'Titre', flex: 1, minWidth: 200 },
  { field: 'departementId', headerName: 'D\u00e9partement ID', width: 150 },
  {
    field: 'createdAt',
    headerName: 'Cr\u00e9\u00e9 le',
    width: 150,
    valueFormatter: (value: string) => value ? format(new Date(value), 'dd/MM/yyyy') : '',
  },
];

export default function ProgramsPage() {
  const { data: departments } = useQuery({
    queryKey: ['departments-list'],
    queryFn: () => departmentsApi.getAll({ size: 100 }),
  });

  return (
    <CrudListPage
      api={programsCrudApi}
      entityName="Programme"
      title="Programs"
      subtitle="Manage academic programs"
      addLabel="Add Program"
      columns={columns}
      queryKey="programs"
      searchPlaceholder="Search programs..."
      renderForm={({ open, editingItem, onClose, onFormSuccess }) => (
        <ProgramForm
          open={open}
          program={editingItem}
          departments={departments?.content || []}
          onClose={() => { onClose(); onFormSuccess(); }}
        />
      )}
    />
  );
}
