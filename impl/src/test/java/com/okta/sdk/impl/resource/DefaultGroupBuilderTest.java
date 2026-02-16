package com.okta.sdk.impl.resource;

import com.okta.sdk.resource.api.GroupApi;
import com.okta.sdk.resource.group.GroupBuilder;
import com.okta.sdk.resource.model.AddGroupRequest;
import com.okta.sdk.resource.model.Group;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class DefaultGroupBuilderTest {

    @Test
    public void testBuildWithNameOnly() {
        GroupApi groupApi = mock(GroupApi.class);
        when(groupApi.addGroup(any(AddGroupRequest.class))).thenReturn(new Group());

        GroupBuilder builder = new DefaultGroupBuilder();
        builder.setName("Test Group");
        builder.buildAndCreate(groupApi);

        ArgumentCaptor<AddGroupRequest> captor = ArgumentCaptor.forClass(AddGroupRequest.class);
        verify(groupApi).addGroup(captor.capture());
        assertEquals(captor.getValue().getProfile().getName(), "Test Group");
        assertNull(captor.getValue().getProfile().getDescription());
    }

    @Test
    public void testBuildWithNameAndDescription() {
        GroupApi groupApi = mock(GroupApi.class);
        when(groupApi.addGroup(any(AddGroupRequest.class))).thenReturn(new Group());

        GroupBuilder builder = new DefaultGroupBuilder();
        builder.setName("Test Group").setDescription("A test group");
        builder.buildAndCreate(groupApi);

        ArgumentCaptor<AddGroupRequest> captor = ArgumentCaptor.forClass(AddGroupRequest.class);
        verify(groupApi).addGroup(captor.capture());
        assertEquals(captor.getValue().getProfile().getName(), "Test Group");
        assertEquals(captor.getValue().getProfile().getDescription(), "A test group");
    }
}
