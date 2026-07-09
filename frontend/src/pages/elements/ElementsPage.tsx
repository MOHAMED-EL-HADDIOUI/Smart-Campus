import { useQuery } from '@tanstack/react-query';
import type { GridColDef } from '@mui/x-data-grid';
import { elementsApi, modulesApi } from '../../api/endpoints';
import { buildCrudApiFactory } from '../../api/crudFactory';
import CrudListPage from '../../components/common/CrudListPage';
import ElementForm from './ElementForm';
import type { Element } from '../../types';
import { format } from 'date-fns';

const elementsCrudApi = buildCrudApiFactory<Element, { titre: string; moduleId: number }>('/elements');

const columns: GridColDef[] = [
  { field: 'id', headerName: 'ID', width: 80 },
  { field: 'titre', headerName: 'Titre', flex: 1, minWidth: 200 },
  { field: 'moduleId', headerName: 'Module ID', width: 120 },
  {
    field: 'createdAt',
    headerName: 'Cr\u00e9\u00e9 le',
    width: 150,
    valueFormatter: (value: string) => value ? format(new Date(value), 'dd/MM/yyyy') : '',
  },
];

export default function ElementsPage() {
  const { data: modules } = useQuery({
    queryKey: ['modules-list'],
    queryFn: () => modulesApi.getAll({ size: 100 }),
  });

  return (
    <CrudListPage
      api={elementsCrudApi}
      entityName="\u00c9l\u00e9ment"
      title="Elements"
      subtitle="Manage module elements"
      addLabel="Add Element"
      columns={columns}
      queryKey="elements"
      searchPlaceholder="Search elements..."
      renderForm={({ open, editingItem, onClose, onFormSuccess }) => (
        <ElementForm
          open={open}
          element={editingItem}
          modules={modules?.content || []}
          onClose={() => { onClose(); onFormSuccess(); }}
        />
      )}
    />
  );
}
