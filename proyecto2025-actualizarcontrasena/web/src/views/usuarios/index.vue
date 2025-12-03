<template>
<q-layout view="hHh lpR fFf">
 <q-page-container>
    <div class="q-pa-md">
        <q-table
        title="Lista de Usuarios"
        :columns="columns"
        :rows="state.tableData"
        row-key="idusuario"
        :visible-columns="visibleColumns"
        >
            
        </q-table>


    </div>
 </q-page-container>
</q-layout>
</template>
<script setup>
import {ref,reactive,onMounted} from 'vue'
import {queryUsuarioTable} from '../../api/usuario/usuario'
import { errorMsg } from '../../utils/message';
import Pagination from '../../components/Pagination.vue'

const state = reactive({
blurry:'',
tableData:[],
userObj:{},
current:1,
size: 10,
total:0,
selectedUsuario: null,
}
)
const columns = [
    {name:'idusuario',label:'ID Usuario',align:'center',field:'idusuario',sortable:true},
    {name:'nombre',label:'Nombre',align:'center',field:'idusuario',sortable:true},
    {name:'ap',label:'Apellido \n Paterno',align:'center',field:'ap',sortable:true},
    {name:'am',label:'Apellido \n Materno',align:'center',field:'am',sortable:true}
]
const visibleColumns = ref(['idusuario','nombre', 'ap', 'am'])
const queryUsuarioTableFun=()=>{
//loading.value = true 
const params = {
    blurry: state.blurry,
    size: state.size,
    currentPage: state.current
}
queryUsuarioTable(params)
.then((res)=>{
//loading.value=false
if (res.success) {
    state.tableData = res.data.records
    state.total = res.data.total
} else {
    errorMsg(res.msg)
}
})
.catch(()=>{
    //loading.value= false
    errorMsg('Error al cargar los datos')
})}
onMounted(() => {
queryUsuarioTableFun()
})
</script>
<style lang="sass">
</style> 