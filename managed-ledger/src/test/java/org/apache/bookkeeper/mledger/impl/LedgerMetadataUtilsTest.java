/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.bookkeeper.mledger.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.testng.annotations.Test;

public class LedgerMetadataUtilsTest {

    @Test
    public void testBuildMetadataForTransactionBuffer() {
        String topicName = "persistent://tenant/ns/my-topic";
        Map<String, byte[]> metadata = LedgerMetadataUtils.buildMetadataForTransactionBuffer(topicName);

        assertNotNull(metadata);

        byte[] application = metadata.get(LedgerMetadataUtils.METADATA_PROPERTY_APPLICATION);
        assertNotNull(application);
        assertEquals(application, LedgerMetadataUtils.METADATA_PROPERTY_APPLICATION_PULSAR);

        byte[] component = metadata.get(LedgerMetadataUtils.METADATA_PROPERTY_COMPONENT);
        assertNotNull(component);
        assertEquals(component, LedgerMetadataUtils.METADATA_PROPERTY_COMPONENT_TRANSACTION_BUFFER);
        assertEquals(new String(component, StandardCharsets.UTF_8), "transaction-buffer");

        byte[] topicBytes = metadata.get(LedgerMetadataUtils.METADATA_PROPERTY_TRANSACTION_BUFFER_TOPIC);
        assertNotNull(topicBytes);
        assertEquals(new String(topicBytes, StandardCharsets.UTF_8), topicName);
    }

    @Test
    public void testTransactionBufferMetadataIsDistinctFromManagedLedger() {
        String topicName = "persistent://tenant/ns/my-topic";
        Map<String, byte[]> txnMeta = LedgerMetadataUtils.buildMetadataForTransactionBuffer(topicName);
        Map<String, byte[]> mlMeta = LedgerMetadataUtils.buildBaseManagedLedgerMetadata(topicName);

        byte[] txnComponent = txnMeta.get(LedgerMetadataUtils.METADATA_PROPERTY_COMPONENT);
        byte[] mlComponent = mlMeta.get(LedgerMetadataUtils.METADATA_PROPERTY_COMPONENT);

        assertNotNull(txnComponent);
        assertNotNull(mlComponent);

        String txnComponentStr = new String(txnComponent, StandardCharsets.UTF_8);
        String mlComponentStr = new String(mlComponent, StandardCharsets.UTF_8);

        assertEquals(txnComponentStr, "transaction-buffer");
        assertEquals(mlComponentStr, "managed-ledger");

        // The two component values must be different so operators can distinguish them
        assertFalse(txnComponentStr.equals(mlComponentStr));
    }

    @Test
    public void testTransactionBufferMetadataContainsOwningTopic() {
        String topicName = "persistent://my-tenant/my-ns/my-topic-sub__transaction_pending_ack";
        Map<String, byte[]> metadata = LedgerMetadataUtils.buildMetadataForTransactionBuffer(topicName);

        byte[] topicBytes = metadata.get(LedgerMetadataUtils.METADATA_PROPERTY_TRANSACTION_BUFFER_TOPIC);
        assertNotNull(topicBytes);
        assertEquals(new String(topicBytes, StandardCharsets.UTF_8), topicName);
    }
}
