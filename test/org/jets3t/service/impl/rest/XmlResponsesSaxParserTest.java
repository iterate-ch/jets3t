/*
 * JetS3t : Java S3 Toolkit
 * Project hosted at http://bitbucket.org/jmurty/jets3t/
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jets3t.service.impl.rest;

import org.jets3t.service.Constants;
import org.jets3t.service.Jets3tProperties;
import org.jets3t.service.ServiceException;
import org.jets3t.service.model.StorageObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class XmlResponsesSaxParserTest {

    private static final String LIST_ALL_MY_BUCKETS_RESULT =
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<ListAllMyBucketsResult xmlns=\"http://s3.amazonaws.com/doc/2006-03-01/\">" +
            "<Owner><ID>owner</ID><DisplayName>Owner</DisplayName></Owner>" +
            "<Buckets><Bucket><Name>bucket</Name><CreationDate>2024-01-01T00:00:00.000Z</CreationDate></Bucket></Buckets>" +
            "</ListAllMyBucketsResult>";

    private static final String LIST_BUCKET_RESULT =
        "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<ListBucketResult xmlns=\"http://s3.amazonaws.com/doc/2006-03-01/\">" +
            "<Name>bucket</Name><Prefix></Prefix><Marker></Marker><MaxKeys>1000</MaxKeys><IsTruncated>false</IsTruncated>" +
            "<Contents><Key>key</Key><LastModified>2024-01-01T00:00:00.000Z</LastModified><ETag>\"etag\"</ETag>" +
            "<Size>3</Size><Owner><ID>owner</ID><DisplayName>Owner</DisplayName></Owner><StorageClass>STANDARD</StorageClass></Contents>" +
            "</ListBucketResult>";

    private XmlResponsesSaxParser parser() throws ServiceException {
        return new XmlResponsesSaxParser(Jets3tProperties.getInstance(Constants.JETS3T_PROPERTIES_FILENAME), false);
    }

    private static InputStream stream(final String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void testParseListBucketResponseUnexpectedRootElement() throws Exception {
        try {
            parser().parseListBucketResponse(stream(LIST_ALL_MY_BUCKETS_RESULT));
            fail();
        }
        catch(ServiceException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(
                "Unexpected root element ListAllMyBucketsResult in XML response document, expected ListBucketResult"));
        }
    }

    @Test
    public void testParseListVersionsResponseUnexpectedRootElement() throws Exception {
        try {
            parser().parseListVersionsResponse(stream(LIST_ALL_MY_BUCKETS_RESULT));
            fail();
        }
        catch(ServiceException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(
                "Unexpected root element ListAllMyBucketsResult in XML response document, expected ListVersionsResult"));
        }
    }

    @Test
    public void testParseListMyBucketsResponseUnexpectedRootElement() throws Exception {
        try {
            parser().parseListMyBucketsResponse(stream(LIST_BUCKET_RESULT));
            fail();
        }
        catch(ServiceException e) {
            assertTrue(e.getMessage(), e.getMessage().contains(
                "Unexpected root element ListBucketResult in XML response document, expected ListAllMyBucketsResult"));
        }
    }

    @Test
    public void testParseListBucketResponse() throws Exception {
        final XmlResponsesSaxParser.ListBucketHandler handler = parser().parseListBucketResponse(stream(LIST_BUCKET_RESULT));
        final StorageObject[] objects = handler.getObjects();
        assertEquals(1, objects.length);
        assertEquals("key", objects[0].getKey());
        assertEquals("bucket", objects[0].getBucketName());
        assertEquals(3L, objects[0].getContentLength());
        assertEquals("owner", objects[0].getOwner().getId());
        assertFalse(handler.isListingTruncated());
    }

    @Test
    public void testParseListMyBucketsResponse() throws Exception {
        final XmlResponsesSaxParser.ListAllMyBucketsHandler handler = parser().parseListMyBucketsResponse(stream(LIST_ALL_MY_BUCKETS_RESULT));
        assertEquals(1, handler.getBuckets().length);
        assertEquals("bucket", handler.getBuckets()[0].getName());
        assertEquals("owner", handler.getOwner().getId());
    }
}
