<template>
  <div class="q-pa-md">
    <q-table
      class="my-sticky-header-column-table"
      flat bordered
      title="Listado de Materias"
      color="primary"
      table-class="text-grey-8"
      table-header-class="text-brown"
      :rows="state.tableData"
      :columns="columns"
      row-key="codmat"
      :visible-columns="visibleColumns"
      :pagination.sync="pagination"
    >
      <!-- Columna de Estado con Icono -->
      <template v-slot:body-cell-estado="props">
        <q-td :props="props">
          <q-icon 
            :name="props.row.estado === 1 ? 'check_circle' : 'cancel'" 
            :color="props.row.estado === 1 ? 'positive' : 'negative'"
            size="sm"
          >
            <q-tooltip>{{ props.row.estado === 1 ? 'Activo' : 'Baja' }}</q-tooltip>
          </q-icon>
        </q-td>
      </template>
    </q-table>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { queryMateriasTable } from '../../api/materias/materias'
import { errorMsg } from '../../utils/message'

// ESTADO DE LA TABLA
const state = reactive({
  tableData: [],
  current: 1,
  size: 10,
  total: 0
})

const columns = [
  { name: 'codmat', label: 'Código', align: 'center', field: 'codmat', sortable: true },
  { name: 'nombre', label: 'Nombre', align: 'left', field: 'nombre', sortable: true },
  { name: 'nombreNivel', label: 'Nivel', align: 'center', field: 'nombreNivel', sortable: true },
  { name: 'estado', label: 'Estado', align: 'center', field: 'estado', sortable: true }
]

const visibleColumns = ref(['codmat', 'nombre', 'nombreNivel', 'estado'])

// Configuración de paginación
const pagination = ref({
  page: 1,
  rowsPerPage: 10,
  rowsNumber: 0
})

// Funcion principal para consultar la tabla
const queryMateriasTableFun = () => {
  const params = {
    size: state.size,
    currentPage: state.current
  }
  queryMateriasTable(params)
    .then((res) => {
      if (res.success) {
        state.tableData = res.data.records
        state.total = res.data.total
        pagination.value.page = state.current
        pagination.value.rowsPerPage = state.size
        pagination.value.rowsNumber = res.data.total
      } else {
        errorMsg(res.msg || 'Error al cargar los datos de materias.')
      }
    })
    .catch(() => {
      errorMsg('Error al cargar los datos')
    })
}

onMounted(() => {
  queryMateriasTableFun()
})
</script>

<style lang="sass">
.my-sticky-header-column-table
  height: 80vh
  width: 100%
  max-width: 100%
  background: white

  tr th
    position: sticky
    z-index: 2
    background: #00b4ff

  thead tr:first-child th
    top: 0
    z-index: 3

  td:first-child, th:first-child
    position: sticky
    left: 0
    background-color: #e0f7ff
</style>
