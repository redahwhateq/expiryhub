package com.expiryhub.app.domain

import app.cash.turbine.test
import com.expiryhub.app.domain.model.*
import com.expiryhub.app.domain.repository.ExpiryRepository
import com.expiryhub.app.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ObserveFilteredItemsTest {
    @Test fun `search includes name and note and sorts by expiry`() = runTest {
        val today=LocalDate.of(2026,7,5);val repo=FakeRepository()
        repo.data.value=listOf(item("2","Other",today.plusDays(5),"milk note"),item("1","Milk",today.plusDays(2),null),item("3","Bread",today.plusDays(1),null))
        ObserveFilteredItems(repo)(ItemQuery(text="milk"),today).test { assertEquals(listOf("1","2"),awaitItem().map{it.id});cancelAndIgnoreRemainingEvents() }
    }
    private fun item(id:String,name:String,date:LocalDate,note:String?)=ExpiryItem(id,name,Category.FOOD,expiryEpochDay=date.toEpochDay(),note=note,createdAt=0,updatedAt=0)
    private class FakeRepository:ExpiryRepository{
        val data=MutableStateFlow<List<ExpiryItem>>(emptyList());override fun observeAll()=data
        override suspend fun get(id:String)=data.value.find{it.id==id};override suspend fun upsert(item:ExpiryItem){data.value=data.value.filterNot{it.id==item.id}+item}
        override suspend fun delete(item:ExpiryItem){data.value-=item};override suspend fun replaceAll(items:List<ExpiryItem>){data.value=items};override suspend fun deleteAll(){data.value=emptyList()}
    }
}
